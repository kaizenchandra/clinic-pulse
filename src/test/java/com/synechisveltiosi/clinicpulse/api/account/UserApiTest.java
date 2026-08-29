package com.synechisveltiosi.clinicpulse.api.account;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserApiTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    @DisplayName("Valid RegisterRequest passes validation")
    void validRegisterRequest_passesValidation() {
        UserApi.UserRegisterRequest request = new UserApi.UserRegisterRequest(
                "johndoe",
                "john.doe@example.com",
                "securePassword123",
                "John",
                "Doe",
                "USER"
        );

        Set<ConstraintViolation<UserApi.UserRegisterRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Expected no violations for valid RegisterRequest");

        assertEquals("johndoe", request.username());
        assertEquals("john.doe@example.com", request.email());
        assertEquals("securePassword123", request.password());
        assertEquals("John", request.firstName());
        assertEquals("Doe", request.lastName());
        assertEquals("USER", request.role());
    }

    @Test
    @DisplayName("Invalid RegisterRequest fails validation with expected field violations")
    void invalidRegisterRequest_failsValidation() {
        UserApi.UserRegisterRequest invalidRequest = new UserApi.UserRegisterRequest(
                "ab",
                "invalid-email-format",
                "12345",
                "",
                "",
                null
        );

        Set<ConstraintViolation<UserApi.UserRegisterRequest>> violations = validator.validate(invalidRequest);
        assertFalse(violations.isEmpty(), "Expected validation violations");

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("username")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("password")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("firstName")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("lastName")));
    }

    @Test
    @DisplayName("Valid LoginRequest passes validation")
    void validLoginRequest_passesValidation() {
        UserApi.UserLoginRequest request = new UserApi.UserLoginRequest("johndoe", "securePassword123");

        Set<ConstraintViolation<UserApi.UserLoginRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Expected no violations for valid LoginRequest");

        assertEquals("johndoe", request.username());
        assertEquals("securePassword123", request.password());
    }

    @Test
    @DisplayName("Invalid LoginRequest fails validation with blank fields")
    void invalidLoginRequest_failsValidation() {
        UserApi.UserLoginRequest request = new UserApi.UserLoginRequest("", "");

        Set<ConstraintViolation<UserApi.UserLoginRequest>> violations = validator.validate(request);
        assertEquals(2, violations.size());
    }

    @Test
    @DisplayName("UserResponse, AuthResponse and LoginResponse instantiate correctly")
    void responseRecords_instantiateCorrectly() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserApi.UserResponse userResponse = new UserApi.UserResponse(
                id,
                "johndoe",
                "john@example.com",
                "+1-555-0100",
                true,
                false,
                "John",
                "Doe",
                "USER",
                true,
                now
        );

        assertEquals(id, userResponse.uuid());
        assertEquals("johndoe", userResponse.username());
        assertEquals("john@example.com", userResponse.email());
        assertEquals("+1-555-0100", userResponse.mobileNumber());
        assertTrue(userResponse.emailVerified());
        assertFalse(userResponse.mobileVerified());
        assertEquals("John", userResponse.firstName());
        assertEquals("Doe", userResponse.lastName());
        assertEquals("USER", userResponse.role());
        assertTrue(userResponse.enabled());
        assertEquals(now, userResponse.createdAt());

        UserApi.AuthResponse authResponse = new UserApi.AuthResponse("token-123", userResponse);
        assertEquals("token-123", authResponse.token());
        assertEquals("Bearer", authResponse.tokenType());
        assertEquals(userResponse, authResponse.user());

        UserApi.LoginResponse loginResponse = new UserApi.LoginResponse("token-456", userResponse);
        assertEquals("token-456", loginResponse.token());
        assertEquals("Bearer", loginResponse.tokenType());
        assertEquals(userResponse, loginResponse.user());
    }
}
