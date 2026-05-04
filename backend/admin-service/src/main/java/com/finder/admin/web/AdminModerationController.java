package com.finder.admin.web;

import java.util.List;

import com.finder.admin.dto.BlockedMessageView;
import com.finder.admin.dto.ComplaintMvpView;
import com.finder.admin.service.ModerationService;
import com.finder.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/moderation")
@Tag(name = "Admin: модерация", description = "Только role=ADMIN в JWT (claim `role`)")
public class AdminModerationController {

    private final ModerationService moderationService;

    public AdminModerationController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @GetMapping("/blocked-messages")
    @Operation(summary = "Заблокированные по ML сообщения (лог из Kafka → PostgreSQL)")
    public ResponseEntity<ApiResponse<List<BlockedMessageView>>> blockedMessages() {
        return ResponseEntity.ok(ApiResponse.ok(moderationService.listBlockedMessages()));
    }

    @GetMapping("/complaints")
    @Operation(summary = "Жалобы (MVP): записи в PostgreSQL, наполнение — отдельными флоу")
    public ResponseEntity<ApiResponse<List<ComplaintMvpView>>> complaintsMvp() {
        return ResponseEntity.ok(ApiResponse.ok(moderationService.listComplaintsMvp()));
    }
}
