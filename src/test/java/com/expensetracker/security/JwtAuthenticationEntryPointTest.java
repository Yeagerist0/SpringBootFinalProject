package com.expensetracker.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class JwtAuthenticationEntryPointTest {

    @Test
    void sends401WithRedactedMessageEvenWhenExceptionIsNull() throws Exception {
        JwtAuthenticationEntryPoint entryPoint = new JwtAuthenticationEntryPoint();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);

        entryPoint.commence(req, res, new BadCredentialsException("internal-cause-leak"));
        verify(res).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");

        HttpServletResponse res2 = mock(HttpServletResponse.class);
        entryPoint.commence(req, res2, null);
        verify(res2).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
    }
}
