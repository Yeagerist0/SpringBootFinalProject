package com.expensetracker.controller;

import com.expensetracker.exception.UnauthorizedException;
import com.expensetracker.repository.RefreshTokenRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.security.JwtTokenProvider;
import com.expensetracker.security.UserPrincipal;
import com.expensetracker.service.AuthService;
import com.expensetracker.util.RateLimitUtil;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AuthControllerTest {

    @Test
    void logoutGuardsNullPrincipalAndDeletesRefreshTokens() {
        RefreshTokenRepository refreshRepo = mock(RefreshTokenRepository.class);
        AuthService authService = new AuthService(
                mock(UserRepository.class),
                refreshRepo,
                new BCryptPasswordEncoder(),
                mock(AuthenticationManager.class),
                new JwtTokenProvider(),
                null,
                null
        );
        RateLimitUtil rateLimit = new RateLimitUtil();
        ReflectionTestUtils.setField(rateLimit, "enabled", false);

        AuthController controller = new AuthController(authService, rateLimit);
        assertThrows(UnauthorizedException.class, () -> controller.logout(null));

        UserPrincipal user = new UserPrincipal("u1", "alice", "a@x.com", "pw", List.of(), true, true, true, true);
        assertEquals(200, controller.logout(user).getStatusCode().value());
        verify(refreshRepo).deleteByUserId("u1");
    }
}
