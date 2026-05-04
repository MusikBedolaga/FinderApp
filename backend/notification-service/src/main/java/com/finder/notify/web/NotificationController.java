package com.finder.notify.web;

import java.util.List;
import java.util.UUID;

import com.finder.common.api.ApiResponse;
import com.finder.notify.dto.NotificationView;
import com.finder.notify.service.NotificationQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Уведомления (Kafka → PostgreSQL, MVP без push/email)")
public class NotificationController {

    private final NotificationQueryService service;

    public NotificationController(NotificationQueryService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Список моих уведомлений")
    public ResponseEntity<ApiResponse<List<NotificationView>>> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        var me = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(service.my(me, size)));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Пометить уведомление прочитанным")
    public ResponseEntity<ApiResponse<Void>> readOne(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        var me = UUID.fromString(jwt.getSubject());
        service.markRead(me, id);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/read-all")
    @Operation(summary = "Пометить все уведомления прочитанными")
    public ResponseEntity<ApiResponse<Void>> readAll(@AuthenticationPrincipal Jwt jwt) {
        var me = UUID.fromString(jwt.getSubject());
        service.markAllRead(me);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
