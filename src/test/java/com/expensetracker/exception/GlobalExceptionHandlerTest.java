package com.expensetracker.exception;

import com.expensetracker.dto.common.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesBothObjectErrorsAndFieldErrorsWithoutClassCast() throws NoSuchMethodException {
        WebRequest req = mock(WebRequest.class);
        when(req.getDescription(false)).thenReturn("uri=/api/expenses");

        MethodParameter param = new MethodParameter(Object.class.getMethod("toString"), -1);
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "budgetRequest");
        binding.addError(new ObjectError("budgetRequest", "Date range invalid"));
        binding.addError(new FieldError("budgetRequest", "amount", "Amount required"));

        ResponseEntity<ErrorResponse> resp = handler.handleMethodArgumentNotValidException(
                new MethodArgumentNotValidException(param, binding), req);
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals(2, resp.getBody().getValidationErrors().size());
        assertEquals("budgetRequest", resp.getBody().getValidationErrors().get(0).getField());
    }

    @Test
    void mapsAccessDeniedRateLimitAndRedactsInternalErrors() {
        WebRequest req = mock(WebRequest.class);
        when(req.getDescription(false)).thenReturn("uri=/api/budgets");

        assertEquals(HttpStatus.FORBIDDEN,
                handler.handleAccessDeniedException(new AccessDeniedException("no"), req).getStatusCode());
        assertEquals(HttpStatus.TOO_MANY_REQUESTS,
                handler.handleRateLimitExceededException(new RateLimitExceededException("slow down"), req).getStatusCode());

        ResponseEntity<ErrorResponse> internal = handler.handleGlobalException(
                new RuntimeException("sensitive-mongo-uri"), req);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, internal.getStatusCode());
        assertFalse(internal.getBody().getMessage().contains("sensitive-mongo-uri"));
    }
}
