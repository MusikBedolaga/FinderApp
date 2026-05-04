package com.finder.auth.service;

import com.finder.auth.config.AuthAppProperties;
import com.finder.auth.config.JwtProperties;
import com.finder.auth.domain.Gender;
import com.finder.auth.domain.UserEntity;
import com.finder.auth.domain.UserRole;
import com.finder.auth.domain.UserStatus;
import com.finder.auth.dto.LoginRequest;
import com.finder.auth.dto.RegisterRequest;
import com.finder.auth.jwt.JwtService;
import com.finder.auth.kafka.UserRegisteredKafkaProducer;
import com.finder.auth.repo.UserRepository;
import com.finder.auth.tokens.EmailVerificationTokenService;
import com.finder.auth.tokens.PasswordResetTokenService;
import com.finder.auth.tokens.RefreshTokenService;
import com.finder.common.exception.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private JwtProperties jwtProperties;
    @Mock
    private RefreshTokenService refreshTokenService;
    @Mock
    private PasswordResetTokenService passwordResetTokenService;
    @Mock
    private EmailVerificationTokenService emailVerificationTokenService;
    @Mock
    private UserRegisteredKafkaProducer userRegisteredKafkaProducer;
    @Mock
    private AuthAppProperties authAppProperties;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                jwtService,
                jwtProperties,
                refreshTokenService,
                passwordResetTokenService,
                emailVerificationTokenService,
                userRegisteredKafkaProducer,
                authAppProperties
        );
    }

    @Test
    void register_createsUser_andSendsKafka() {
        when(userRepository.existsByEmailIgnoreCase("a@a.com")).thenReturn(false);
        when(passwordEncoder.encode("password12")).thenReturn("hash");
        when(jwtService.createAccessToken(any(), eq(UserRole.USER), eq(UserStatus.ACTIVE))).thenReturn("at");
        when(jwtProperties.getAccessTokenMinutes()).thenReturn(15L);
        when(refreshTokenService.issue(any())).thenReturn("rt");
        when(emailVerificationTokenService.issue(any())).thenReturn("ev");
        when(authAppProperties.isExposeEmailVerificationTokenInResponse()).thenReturn(true);
        when(userRepository.saveAndFlush(any(UserEntity.class))).thenAnswer(inv -> {
            UserEntity e = inv.getArgument(0);
            e.setId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
            return e;
        });

        var req = new RegisterRequest();
        req.setEmail("a@a.com");
        req.setPassword("password12");
        req.setFirstName("I");
        req.setLastName("Am");
        req.setAge(25);
        req.setGender(Gender.MALE);

        var out = authService.register(req);

        assertThat(out.getUserId()).isNotNull();
        assertThat(out.getAccessToken()).isEqualTo("at");
        assertThat(out.getRefreshToken()).isEqualTo("rt");
        assertThat(out.getEmailVerificationToken()).isEqualTo("ev");

        var cap = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).saveAndFlush(cap.capture());
        assertThat(cap.getValue().getEmail()).isEqualTo("a@a.com");
        assertThat(cap.getValue().isEmailVerified()).isFalse();
        verify(userRegisteredKafkaProducer).send(cap.getValue());
    }

    @Test
    void register_throwsWhenEmailExists() {
        when(userRepository.existsByEmailIgnoreCase("x@x.com")).thenReturn(true);
        var req = new RegisterRequest();
        req.setEmail("x@x.com");
        req.setPassword("password12");
        req.setFirstName("A");
        req.setLastName("B");
        req.setAge(20);
        req.setGender(Gender.FEMALE);
        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "EMAIL_TAKEN");
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void login_rejectsWhenBadPassword() {
        var u = new UserEntity();
        u.setId(UUID.randomUUID());
        u.setEmail("a@a.com");
        u.setPasswordHash("hash");
        u.setStatus(UserStatus.ACTIVE);
        u.setFirstName("A");
        u.setLastName("B");
        u.setEmailVerified(true);
        when(userRepository.findByEmailIgnoreCase("a@a.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);
        var req = new LoginRequest();
        req.setEmail("a@a.com");
        req.setPassword("wrong");
        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", "BAD_CREDENTIALS");
    }

    @Test
    void logout_revokesRefresh() {
        var req = new com.finder.auth.dto.LogoutRequest();
        req.setRefreshToken("r1");
        doNothing().when(refreshTokenService).revoke("r1");
        authService.logout(req);
        verify(refreshTokenService).revoke("r1");
    }
}
