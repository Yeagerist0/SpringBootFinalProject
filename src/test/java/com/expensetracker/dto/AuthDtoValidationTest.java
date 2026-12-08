package com.expensetracker.dto;

import com.expensetracker.dto.auth.LoginRequest;
import com.expensetracker.dto.auth.RefreshTokenRequest;
import com.expensetracker.dto.auth.RegisterRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthDtoValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validatesRegisterLoginAndRefreshTokenConstraints() {
        RegisterRequest reg = new RegisterRequest();
        reg.setUsername("alice_01");
        reg.setEmail("alice@example.com");
        reg.setPassword("Strong@123");
        reg.setFirstName("Alice");
        reg.setLastName("Jain");
        reg.setPhoneNumber("+919876543210");
        assertTrue(validator.validate(reg).isEmpty());

        reg.setPassword("weak");
        assertFalse(validator.validate(reg).isEmpty());

        LoginRequest login = new LoginRequest();
        assertFalse(validator.validate(login).isEmpty());
        login.setUsernameOrEmail("alice");
        login.setPassword("pw");
        assertTrue(validator.validate(login).isEmpty());

        RefreshTokenRequest refresh = new RefreshTokenRequest();
        assertFalse(validator.validate(refresh).isEmpty());
    }
}
