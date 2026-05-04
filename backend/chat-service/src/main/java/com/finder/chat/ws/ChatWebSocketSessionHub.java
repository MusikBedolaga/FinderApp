package com.finder.chat.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory пуши по chatId (MVP).
 */
@Component
public class ChatWebSocketSessionHub {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketSessionHub.class);
    private final ConcurrentHashMap<String, Set<WebSocketSession>> byChat = new ConcurrentHashMap<>();

    public void add(String chatId, WebSocketSession session) {
        byChat
                .computeIfAbsent(chatId, k -> ConcurrentHashMap.newKeySet())
                .add(session);
    }

    public void remove(String chatId, WebSocketSession session) {
        var set = byChat.get(chatId);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                byChat.remove(chatId, set);
            }
        }
    }

    public void broadcast(String chatId, String json) {
        var set = byChat.get(chatId);
        if (set == null) {
            return;
        }
        for (var s : set) {
            if (s.isOpen()) {
                try {
                    s.sendMessage(new TextMessage(json));
                } catch (IOException e) {
                    log.warn("ws send", e);
                }
            }
        }
    }
}
