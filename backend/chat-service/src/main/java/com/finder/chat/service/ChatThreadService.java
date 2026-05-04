package com.finder.chat.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import com.finder.chat.domain.ChatDocument;
import com.finder.chat.domain.MessageDocument;
import com.finder.chat.domain.MessageStatus;
import com.finder.chat.dto.ChatListItemResponse;
import com.finder.chat.dto.MessageView;
import com.finder.chat.dto.SendMessageRequest;
import com.finder.chat.kafka.MessageEventProducer;
import com.finder.chat.ml.MlToxicityClient;
import com.finder.chat.repo.ChatRepository;
import com.finder.chat.repo.MessageRepository;
import com.finder.chat.ws.ChatWebSocketHandler;
import com.finder.common.exception.DomainException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatThreadService {

    private static final int PAGE = 200;
    private static final int PREVIEW_MAX = 120;
    private static final int KAFKA_TEXT_MAX = 2000;
    private static final int BLOCK_PREVIEW_MAX = 200;

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final MlToxicityClient mlToxicityClient;
    private final MessageEventProducer messageEventProducer;
    private final ChatWebSocketHandler webSocketHandler;

    public ChatThreadService(
            ChatRepository chatRepository,
            MessageRepository messageRepository,
            MlToxicityClient mlToxicityClient,
            MessageEventProducer messageEventProducer,
            ChatWebSocketHandler webSocketHandler) {
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
        this.mlToxicityClient = mlToxicityClient;
        this.messageEventProducer = messageEventProducer;
        this.webSocketHandler = webSocketHandler;
    }

    @Transactional(readOnly = true)
    public List<ChatListItemResponse> myChats(UUID me) {
        var su = me.toString();
        var all = chatRepository.findByParticipantIdsContaining(su);
        return all.stream()
                .map(c -> toItem(c, me))
                .sorted(Comparator.comparing(
                                (ChatListItemResponse x) ->
                                        x.getLastMessageAt() == null
                                                ? java.time.Instant.EPOCH
                                                : x.getLastMessageAt()
                        )
                        .reversed()
                )
                .collect(Collectors.toList());
    }

    private ChatListItemResponse toItem(ChatDocument c, UUID me) {
        var r = new ChatListItemResponse();
        r.setId(c.getId());
        r.setMatchId(c.getMatchId());
        r.setLastMessagePreview(c.getLastMessagePreview());
        r.setLastMessageAt(c.getLastMessageAt());
        r.setUpdatedAt(c.getUpdatedAt());
        var meStr = me.toString();
        if (c.getParticipantIds() != null) {
            c.getParticipantIds().stream()
                    .filter(id -> !id.equals(meStr))
                    .findFirst()
                    .ifPresent(other -> r.setOtherUserId(UUID.fromString(other)));
        }
        return r;
    }

    @Transactional(readOnly = true)
    public List<MessageView> history(String chatId, UUID me) {
        var chat = getChatOrNotFound(chatId);
        if (!chat.hasParticipant(me)) {
            throw new DomainException("FORBIDDEN", "Нет доступа к чату");
        }
        var p = messageRepository.findByChatIdOrderByCreatedAtAsc(
                chatId, PageRequest.of(0, PAGE, Sort.by(Sort.Direction.ASC, "createdAt"))
        );
        return p.stream().map(this::toMsg).toList();
    }

    @Transactional
    public MessageView send(String chatId, UUID me, SendMessageRequest request) {
        var chat = getChatOrNotFound(chatId);
        if (!chat.hasParticipant(me)) {
            throw new DomainException("FORBIDDEN", "Нет доступа к чату");
        }
        var t = request.getText() != null ? request.getText().trim() : "";
        if (t.isEmpty()) {
            throw new DomainException("EMPTY", "Пустое сообщение");
        }
        var r = mlToxicityClient.predict(t);
        if (r == null) {
            throw new DomainException("ML", "ML-сервис недоступен");
        }
        if (r.isBan()) {
            var sample = t.length() > BLOCK_PREVIEW_MAX ? t.substring(0, BLOCK_PREVIEW_MAX) : t;
            messageEventProducer.messageBlocked(chatId, me, sample, r.getScore());
            webSocketHandler.broadcastEvent(
                    chatId, new WsEvent("MESSAGE_BLOCKED", Map.of("score", r.getScore()))
            );
            throw new DomainException("MESSAGE_BLOCKED", "Сообщение заблокировано (токсичность)");
        }
        var m = MessageDocument.createSent(chatId, me, t, r.getScore());
        messageRepository.save(m);
        var now = m.getCreatedAt();
        var preview = t.length() > PREVIEW_MAX ? t.substring(0, PREVIEW_MAX) : t;
        chat.setLastMessagePreview(preview);
        chat.setLastMessageAt(now);
        chat.setUpdatedAt(now);
        chatRepository.save(chat);
        var other = otherParticipantId(chat, me);
        var recipient = UUID.fromString(other);
        var textForKafka = t.length() > KAFKA_TEXT_MAX ? t.substring(0, KAFKA_TEXT_MAX) : t;
        messageEventProducer.messageCreated(
                m.getId(),
                chatId,
                me,
                recipient,
                textForKafka,
                r.getScore(),
                now.toString()
        );
        messageEventProducer.newMessageForNotification(
                chatId, me, recipient, preview
        );
        var view = toMsg(m);
        webSocketHandler.broadcastEvent(chatId, new WsEvent("NEW_MESSAGE", view));
        return view;
    }

    private String otherParticipantId(ChatDocument c, UUID me) {
        var s = me.toString();
        if (c.getParticipantIds() == null) {
            throw new DomainException("INTERNAL", "Некорректный чат");
        }
        for (String id : c.getParticipantIds()) {
            if (!id.equals(s)) {
                return id;
            }
        }
        throw new DomainException("INTERNAL", "Собеседник не найден");
    }

    @Transactional
    public void markMessageRead(String chatId, String messageId, UUID me) {
        var chat = getChatOrNotFound(chatId);
        if (!chat.hasParticipant(me)) {
            throw new DomainException("FORBIDDEN", "Нет доступа к чату");
        }
        var msg = messageRepository
                .findByIdAndChatId(messageId, chatId)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Сообщение не найдено"));
        if (msg.getSenderId().equals(me.toString())) {
            throw new DomainException("INVALID", "Нельзя отметить прочтение своего сообщения");
        }
        if (msg.getStatus() == MessageStatus.READ) {
            return;
        }
        msg.setStatus(MessageStatus.READ);
        messageRepository.save(msg);
    }

    private ChatDocument getChatOrNotFound(String id) {
        return chatRepository
                .findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Чат не найден"));
    }

    private MessageView toMsg(MessageDocument m) {
        var v = new MessageView();
        v.setId(m.getId());
        v.setSenderId(UUID.fromString(m.getSenderId()));
        v.setText(m.getText());
        v.setStatus(m.getStatus() != null ? m.getStatus() : MessageStatus.SENT);
        v.setToxicityScore(m.getToxicityScore());
        v.setCreatedAt(m.getCreatedAt());
        return v;
    }

    public record WsEvent(String type, Object payload) {}
}
