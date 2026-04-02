package com.expensetracker.service;

import com.expensetracker.dto.auth.AuthResponse;
import com.expensetracker.dto.auth.RefreshTokenRequest;
import com.expensetracker.dto.auth.RegisterRequest;
import com.expensetracker.exception.BadRequestException;
import com.expensetracker.exception.UnauthorizedException;
import com.expensetracker.model.RefreshToken;
import com.expensetracker.model.User;
import com.expensetracker.repository.RefreshTokenRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UserRepository userRepository;
    private RefreshTokenRepository refreshTokenRepository;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        JwtTokenProvider provider = new JwtTokenProvider();
        String b64 = Base64.getEncoder().encodeToString(
                "test-hs512-secret-key-must-be-at-least-64-bytes-long-for-security-checks".getBytes(StandardCharsets.UTF_8));
        ReflectionTestUtils.setField(provider, "jwtSecret", b64);
        ReflectionTestUtils.setField(provider, "jwtExpiration", 60_000L);
        ReflectionTestUtils.setField(provider, "jwtRefreshExpiration", 120_000L);

        authService = new AuthService(
                userRepository,
                refreshTokenRepository,
                new BCryptPasswordEncoder(),
                mock(AuthenticationManager.class),
                provider,
                null,
                null
        );
    }

    @Test
    void normalizesUsernameAndEmailWhenCheckingDuplicates() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("  alice ");
        req.setEmail("Alice@Example.COM ");
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(req));
    }

    @Test
    void rotatesRefreshTokenAndDeletesExpiredTokens() {
        assertThrows(UnauthorizedException.class, () -> authService.refreshToken(new RefreshTokenRequest()));

        RefreshToken expired = new RefreshToken();
        expired.setToken("old-tok");
        expired.setUserId("u1");
        expired.setExpiryDate(LocalDateTime.now().minusMinutes(5));
        when(refreshTokenRepository.findByToken("old-tok")).thenReturn(Optional.of(expired));
        RefreshTokenRequest expReq = new RefreshTokenRequest();
        expReq.setRefreshToken("old-tok");
        assertThrows(UnauthorizedException.class, () -> authService.refreshToken(expReq));
        verify(refreshTokenRepository).delete(expired);

        RefreshToken valid = new RefreshToken();
        valid.setToken("good-tok");
        valid.setUserId("u1");
        valid.setExpiryDate(LocalDateTime.now().plusDays(1));
        User u = new User();
        u.setId("u1");
        u.setUsername("alice");
        u.setEmail("alice@example.com");
        u.setRoles(Set.of(User.Role.ROLE_USER));
        when(refreshTokenRepository.findByToken("good-tok")).thenReturn(Optional.of(valid));
        when(userRepository.findById("u1")).thenReturn(Optional.of(u));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        RefreshTokenRequest okReq = new RefreshTokenRequest();
        okReq.setRefreshToken("good-tok");
        AuthResponse resp = authService.refreshToken(okReq);
        assertNotEquals("good-tok", resp.getRefreshToken());
        verify(refreshTokenRepository).deleteByUserId("u1");
    }
}
