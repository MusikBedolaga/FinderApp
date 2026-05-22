package com.finder.chat.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.finder.chat.domain.ChatDocument;
import com.finder.chat.domain.MessageDocument;
import com.finder.chat.dto.SendMessageRequest;
import com.finder.chat.kafka.MessageEventProducer;
import com.finder.chat.ml.MlToxicityClient;
import com.finder.chat.repo.ChatRepository;
import com.finder.chat.repo.MessageRepository;
import com.finder.chat.ws.ChatWebSocketHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatThreadServiceTest {

    @Mock
    private ChatRepository chatRepository;
    @Mock
    private MessageRepository messageRepository;
    @Mock
    private MlToxicityClient mlToxicityClient;
    @Mock
    private MessageEventProducer messageEventProducer;
    @Mock
    private ChatWebSocketHandler webSocketHandler;

    @Test
    void send_savesMessageAndUpdatesChatAfterMlPasses() {
        var me = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        var other = UUID.fromString("6ba7b810-9dad-11d1-80b4-00c04fd430c8");
        var chat = new ChatDocument();
        chat.setId("chat-1");
        chat.setParticipantIds(List.of(me.toString(), other.toString()));
        when(chatRepository.findById("chat-1")).thenReturn(Optional.of(chat));

        var ml = new MlToxicityClient.MlToxicityResult();
        ml.setScore(0.12);
        ml.setBan(false);
        when(mlToxicityClient.predict("hello")).thenReturn(ml);
        when(messageRepository.save(any(MessageDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var request = new SendMessageRequest();
        request.setText(" hello ");
        var service = new ChatThreadService(
                chatRepository,
                messageRepository,
                mlToxicityClient,
                messageEventProducer,
                webSocketHandler
        );

        var view = service.send("chat-1", me, request);

        assertThat(view.getText()).isEqualTo("hello");
        assertThat(chat.getLastMessagePreview()).isEqualTo("hello");
        assertThat(chat.getLastMessageAt()).isNotNull();
        verify(messageEventProducer).messageCreated(
                eq(view.getId()),
                eq("chat-1"),
                eq(me),
                eq(other),
                eq("hello"),
                eq(0.12),
                any()
        );
        verify(messageEventProducer).newMessageForNotification("chat-1", me, other, "hello");
        verify(webSocketHandler).broadcastEvent(eq("chat-1"), any(ChatThreadService.WsEvent.class));

        var savedChat = ArgumentCaptor.forClass(ChatDocument.class);
        verify(chatRepository).save(savedChat.capture());
        assertThat(savedChat.getValue().getUpdatedAt()).isEqualTo(chat.getLastMessageAt());
    }
}
