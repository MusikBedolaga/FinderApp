package com.finder.auth.web;

import com.finder.auth.dto.AuthUserResponse;
import com.finder.auth.dto.ForgotPasswordRequest;
import com.finder.auth.dto.LoginRequest;
import com.finder.auth.dto.LogoutRequest;
import com.finder.auth.dto.RefreshRequest;
import com.finder.auth.dto.RegisterRequest;
import com.finder.auth.dto.RegisterResponse;
import com.finder.auth.dto.ResetPasswordRequest;
import com.finder.auth.dto.TokenResponse;
import com.finder.auth.dto.VerifyEmailRequest;
import com.finder.auth.service.AuthService;
import com.finder.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Регистрация, JWT, сессии")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Регистрация (событие user.registered в Kafka)")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.register(request)));
    }

    @PostMapping("/login")
    @Operation(summary = "Авторизация")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.login(request)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Новая пара access+refresh (refresh одноразовый)")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.refresh(request.getRefreshToken())));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout: отзыв refresh в Redis (если передан)")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody(required = false) LogoutRequest request) {
        if (request == null) {
            request = new LogoutRequest();
        }
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Подтверждение email по токену")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    @GetMapping("/me")
    @Operation(summary = "Профиль по JWT")
    public ResponseEntity<ApiResponse<AuthUserResponse>> me(@AuthenticationPrincipal Jwt jwt) {
        var id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(authService.meById(id)));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Сброс пароля: токен в Redis (без письма в MVP)")
    public ResponseEntity<ApiResponse<Map<String, String>>> forgot(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(
                ApiResponse.ok(Map.of("message", "Если email зарегистрирован, будет отправлена инструкция (MVP: токен в Redis).")
                )
        );
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Сброс пароля по токену")
    public ResponseEntity<ApiResponse<Void>> reset(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
