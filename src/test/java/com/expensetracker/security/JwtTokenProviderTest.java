package com.expensetracker.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {
    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        provider = new JwtTokenProvider();
        String b64 = Base64.getEncoder().encodeToString(
                "test-hs512-secret-key-must-be-at-least-64-bytes-long-for-security-checks".getBytes(StandardCharsets.UTF_8));
        ReflectionTestUtils.setField(provider, "jwtSecret", b64);
        ReflectionTestUtils.setField(provider, "jwtExpiration", 60_000L);
        ReflectionTestUtils.setField(provider, "jwtRefreshExpiration", 120_000L);
    }

    @Test
    void generatesAndValidatesUserToken() {
        String token = provider.generateToken("user-42");
        assertTrue(provider.validateToken(token));
        assertEquals("user-42", provider.getUserIdFromToken(token));
    }

    @Test
    void rejectsInvalidToken() {
        assertFalse(provider.validateToken("not-a-valid-jwt"));
        assertFalse(provider.validateToken(""));
    }
}
