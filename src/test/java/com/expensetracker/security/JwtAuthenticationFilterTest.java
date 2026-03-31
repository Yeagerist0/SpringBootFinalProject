package com.expensetracker.security;

import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {
    private JwtTokenProvider tokenProvider;
    private UserRepository userRepository;
    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        tokenProvider = new JwtTokenProvider();
        String b64 = Base64.getEncoder().encodeToString(
                "test-hs512-secret-key-must-be-at-least-64-bytes-long-for-security-checks".getBytes(StandardCharsets.UTF_8));
        ReflectionTestUtils.setField(tokenProvider, "jwtSecret", b64);
        ReflectionTestUtils.setField(tokenProvider, "jwtExpiration", 60_000L);
        ReflectionTestUtils.setField(tokenProvider, "jwtRefreshExpiration", 120_000L);

        userRepository = mock(UserRepository.class);
        filter = new JwtAuthenticationFilter(tokenProvider, new CustomUserDetailsService(userRepository));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatesLowercaseBearerToken() throws Exception {
        String token = tokenProvider.generateToken("user-1");
        User u = new User();
        u.setId("user-1");
        u.setUsername("alice");
        u.setEmail("alice@example.com");
        u.setPassword("hashed");
        u.setRoles(Set.of(User.Role.ROLE_USER));
        when(userRepository.findById("user-1")).thenReturn(Optional.of(u));

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        when(req.getHeader("Authorization")).thenReturn("bearer " + token);

        filter.doFilterInternal(req, res, chain);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(req, res);
    }

    @Test
    void clearsContextWhenUserLookupFails() throws Exception {
        String token = tokenProvider.generateToken("missing-user");
        when(userRepository.findById("missing-user")).thenReturn(Optional.empty());

        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        when(req.getHeader("Authorization")).thenReturn("Bearer " + token);

        filter.doFilterInternal(req, res, chain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain).doFilter(req, res);
    }
}
