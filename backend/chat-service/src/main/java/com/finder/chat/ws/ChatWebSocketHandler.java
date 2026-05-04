package com.finder.chat.ws;

import com.finder.chat.repo.ChatRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatWebSocketSessionHub hub;
    private final JwtDecoder jwtDecoder;
    private final ChatRepository chatRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatWebSocketHandler(
            ChatWebSocketSessionHub hub,
            JwtDecoder jwtDecoder,
            ChatRepository chatRepository) {
        this.hub = hub;
        this.jwtDecoder = jwtDecoder;
        this.chatRepository = chatRepository;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        var ctx = readParams(session);
        if (ctx == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        if (!isParticipant(ctx.chatId, ctx.user)) {
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }
        session.getAttributes().put("chatId", ctx.chatId);
        hub.add(ctx.chatId, session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        var chatId = (String) session.getAttributes().get("chatId");
        if (StringUtils.hasText(chatId)) {
            hub.remove(chatId, session);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // ping/pong для проксей (опционально)
        if ("ping".equals(message.getPayload())) {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage("pong"));
            }
        }
    }

    private Ctx readParams(WebSocketSession session) {
        try {
            URI u = session.getUri();
            if (u == null) {
                return null;
            }
            var b = UriComponentsBuilder.fromUri(u).build();
            var token = b.getQueryParams().getFirst("access_token");
            var chatId = b.getQueryParams().getFirst("chatId");
            if (!StringUtils.hasText(token) || !StringUtils.hasText(chatId)) {
                return null;
            }
            var jwt = jwtDecoder.decode(token);
            var sub = UUID.fromString(jwt.getSubject());
            return new Ctx(chatId, sub);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isParticipant(String chatId, UUID user) {
        return chatRepository
                .findById(chatId)
                .map(c -> c.hasParticipant(user))
                .orElse(false);
    }

    public void broadcastEvent(String chatId, Object event) {
        try {
            var json = objectMapper.writeValueAsString(event);
            hub.broadcast(chatId, json);
        } catch (Exception e) {
            // ignore
        }
    }

    private record Ctx(String chatId, UUID user) {
    }
}
