package com.finder.chat.web;

import java.util.List;
import java.util.UUID;

import com.finder.chat.dto.ChatListItemResponse;
import com.finder.chat.dto.MessageView;
import com.finder.chat.dto.SendMessageRequest;
import com.finder.chat.service.ChatThreadService;
import com.finder.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chats")
@Tag(name = "Chats", description = "Чаты и сообщения")
public class ChatController {

    private final ChatThreadService chatThreadService;

    public ChatController(ChatThreadService chatThreadService) {
        this.chatThreadService = chatThreadService;
    }

    @GetMapping
    @Operation(summary = "Список моих чатов (после match)")
    public ResponseEntity<ApiResponse<List<ChatListItemResponse>>> list(@AuthenticationPrincipal Jwt jwt) {
        var me = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(chatThreadService.myChats(me)));
    }

    @GetMapping("/{chatId}/messages")
    @Operation(summary = "История сообщений")
    public ResponseEntity<ApiResponse<List<MessageView>>> history(
            @PathVariable("chatId") String chatId,
            @AuthenticationPrincipal Jwt jwt) {
        var me = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(chatThreadService.history(chatId, me)));
    }

    @PostMapping("/{chatId}/messages")
    @Operation(summary = "Отправить сообщение (сначала ML /predict, затем Kafka message.created / message.blocked)")
    public ResponseEntity<ApiResponse<MessageView>> send(
            @PathVariable("chatId") String chatId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SendMessageRequest request) {
        var me = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(chatThreadService.send(chatId, me, request)));
    }

    @PutMapping("/{chatId}/messages/{messageId}/read")
    @Operation(summary = "Пометить входящее сообщение прочитанным (READ)")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable("chatId") String chatId,
            @PathVariable("messageId") String messageId,
            @AuthenticationPrincipal Jwt jwt) {
        var me = UUID.fromString(jwt.getSubject());
        chatThreadService.markMessageRead(chatId, messageId, me);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
