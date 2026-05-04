package com.finder.auth.service;

import com.finder.auth.config.AuthAppProperties;
import com.finder.auth.config.JwtProperties;
import com.finder.auth.domain.Gender;
import com.finder.auth.domain.UserEntity;
import com.finder.auth.domain.UserRole;
import com.finder.auth.domain.UserStatus;
import com.finder.auth.dto.AuthUserResponse;
import com.finder.auth.dto.LoginRequest;
import com.finder.auth.dto.LogoutRequest;
import com.finder.auth.dto.RegisterRequest;
import com.finder.auth.dto.RegisterResponse;
import com.finder.auth.dto.TokenResponse;
import com.finder.auth.dto.VerifyEmailRequest;
import com.finder.auth.jwt.JwtService;
import com.finder.auth.kafka.UserRegisteredKafkaProducer;
import com.finder.auth.repo.UserRepository;
import com.finder.auth.tokens.EmailVerificationTokenService;
import com.finder.auth.tokens.PasswordResetTokenService;
import com.finder.auth.tokens.RefreshTokenService;
import com.finder.common.exception.DomainException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final EmailVerificationTokenService emailVerificationTokenService;
    private final UserRegisteredKafkaProducer userRegisteredKafkaProducer;
    private final AuthAppProperties authAppProperties;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties,
            RefreshTokenService refreshTokenService,
            PasswordResetTokenService passwordResetTokenService,
            EmailVerificationTokenService emailVerificationTokenService,
            UserRegisteredKafkaProducer userRegisteredKafkaProducer,
            AuthAppProperties authAppProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.refreshTokenService = refreshTokenService;
        this.passwordResetTokenService = passwordResetTokenService;
        this.emailVerificationTokenService = emailVerificationTokenService;
        this.userRegisteredKafkaProducer = userRegisteredKafkaProducer;
        this.authAppProperties = authAppProperties;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.getEmail().trim())) {
            throw new DomainException("EMAIL_TAKEN", "Email уже зарегистрирован");
        }
        var u = new UserEntity();
        u.setEmail(req.getEmail().trim().toLowerCase());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setFirstName(req.getFirstName().trim());
        u.setLastName(req.getLastName().trim());
        u.setAge(req.getAge());
        u.setGender(req.getGender() != null ? req.getGender() : Gender.PREFER_NOT_TO_SAY);
        u.setRole(UserRole.USER);
        u.setStatus(UserStatus.ACTIVE);
        u.setEmailVerified(false);
        userRepository.saveAndFlush(u);

        String evToken = emailVerificationTokenService.issue(u.getId());
        var out = toRegisterResponse(u, evToken);
        userRegisteredKafkaProducer.send(u);
        return out;
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        var u = userRepository
                .findByEmailIgnoreCase(req.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new DomainException("BAD_CREDENTIALS", "Неверный email или пароль"));
        if (u.getStatus() != UserStatus.ACTIVE) {
            throw new DomainException("ACCOUNT_DISABLED", "Аккаунт недоступен");
        }
        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new DomainException("BAD_CREDENTIALS", "Неверный email или пароль");
        }
        return buildTokenResponse(u);
    }

    @Transactional
    public TokenResponse refresh(String refreshToken) {
        var userId = refreshTokenService
                .validateAndDelete(refreshToken)
                .orElseThrow(() -> new DomainException("INVALID_REFRESH", "Недействительный refresh token"));
        var u = userRepository
                .findById(userId)
                .orElseThrow(() -> new DomainException("USER_NOT_FOUND", "Пользователь не найден"));
        if (u.getStatus() != UserStatus.ACTIVE) {
            throw new DomainException("ACCOUNT_DISABLED", "Аккаунт недоступен");
        }
        return buildTokenResponse(u);
    }

    public void logout(LogoutRequest req) {
        if (req.getRefreshToken() != null && !req.getRefreshToken().isBlank()) {
            refreshTokenService.revoke(req.getRefreshToken().trim());
        }
    }

    @Transactional
    public void verifyEmail(VerifyEmailRequest req) {
        var userId = emailVerificationTokenService
                .validateAndDelete(req.getToken().trim())
                .orElseThrow(() -> new DomainException("INVALID_TOKEN", "Недействительный токен подтверждения"));
        var u = userRepository
                .findById(userId)
                .orElseThrow(() -> new DomainException("USER_NOT_FOUND", "Пользователь не найден"));
        u.setEmailVerified(true);
    }

    @Transactional(readOnly = true)
    public AuthUserResponse meById(java.util.UUID userId) {
        return userRepository
                .findById(userId)
                .map(this::toUserResponse)
                .orElseThrow(() -> new DomainException("USER_NOT_FOUND", "Пользователь не найден"));
    }

    @Transactional
    public void forgotPassword(String email) {
        userRepository
                .findByEmailIgnoreCase(email.trim().toLowerCase())
                .ifPresent(u -> passwordResetTokenService.issue(u.getId()));
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        var userId = passwordResetTokenService
                .validateAndDelete(token)
                .orElseThrow(() -> new DomainException("INVALID_TOKEN", "Недействительный или просроченный токен"));
        var u = userRepository
                .findById(userId)
                .orElseThrow(() -> new DomainException("USER_NOT_FOUND", "Пользователь не найден"));
        u.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    private RegisterResponse toRegisterResponse(UserEntity u, String emailVerifToken) {
        var r = new RegisterResponse();
        var tr = buildTokenResponse(u);
        r.setAccessToken(tr.getAccessToken());
        r.setRefreshToken(tr.getRefreshToken());
        r.setExpiresInSeconds(tr.getExpiresInSeconds());
        r.setUserId(u.getId());
        if (authAppProperties.isExposeEmailVerificationTokenInResponse()) {
            r.setEmailVerificationToken(emailVerifToken);
        }
        return r;
    }

    private TokenResponse buildTokenResponse(UserEntity u) {
        var access = jwtService.createAccessToken(u.getId(), u.getRole(), u.getStatus());
        var refresh = refreshTokenService.issue(u.getId());
        long exp = jwtProperties.getAccessTokenMinutes() * 60L;
        return new TokenResponse(access, refresh, exp);
    }

    private AuthUserResponse toUserResponse(UserEntity u) {
        return new AuthUserResponse(
                u.getId(),
                u.getEmail(),
                u.getFirstName(),
                u.getLastName(),
                u.getAge(),
                u.getGender(),
                u.getRole(),
                u.getStatus(),
                u.isEmailVerified(),
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }
}
