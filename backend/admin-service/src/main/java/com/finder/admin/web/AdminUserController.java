package com.finder.admin.web;

import java.util.List;
import java.util.UUID;

import com.finder.admin.dto.AdminUserView;
import com.finder.admin.service.AdminUserService;
import com.finder.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin: пользователи", description = "Только role=ADMIN в JWT (claim `role`)")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping("/users")
    @Operation(summary = "Список пользователей")
    public ResponseEntity<ApiResponse<List<AdminUserView>>> users(
            @RequestParam(name = "size", defaultValue = "100") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminUserService.list(size)));
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "Пользователь по id")
    public ResponseEntity<ApiResponse<AdminUserView>> user(@PathVariable("userId") UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(adminUserService.getById(userId)));
    }

    @PutMapping("/users/{userId}/block")
    @Operation(summary = "Заблокировать пользователя")
    public ResponseEntity<ApiResponse<Void>> block(@PathVariable("userId") UUID userId) {
        adminUserService.setBlocked(userId, true);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PutMapping("/users/{userId}/unblock")
    @Operation(summary = "Разблокировать пользователя")
    public ResponseEntity<ApiResponse<Void>> unblock(@PathVariable("userId") UUID userId) {
        adminUserService.setBlocked(userId, false);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
