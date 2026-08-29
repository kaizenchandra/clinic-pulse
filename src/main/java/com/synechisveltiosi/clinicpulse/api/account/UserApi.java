package com.synechisveltiosi.clinicpulse.api.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class UserApi {

    private UserApi() {
    }

    public record UserRegisterRequest(
            @NotBlank(message = "Username is required")
            @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
            String username,

            @NotBlank(message = "Email is required")
            @Email(message = "Email must be valid")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,

            @NotBlank(message = "First name is required")
            String firstName,

            @NotBlank(message = "Last name is required")
            String lastName,

            String role
    ) {
    }

    public record UserLoginRequest(
            @NotBlank(message = "Username is required")
            String username,

            @NotBlank(message = "Password is required")
            String password
    ) {
    }

    public record UserResponse(
            UUID uuid,
            String username,
            String email,
            String mobileNumber,
            boolean emailVerified,
            boolean mobileVerified,
            String firstName,
            String lastName,
            String role,
            boolean enabled,
            Instant createdAt
    ) {
    }

    public record AuthResponse(
            String token,
            String tokenType,
            Instant expiresAt,
            UserResponse user
    ) {
        public AuthResponse(String token, UserResponse user) {
            this(token, "Bearer", null, user);
        }

        public AuthResponse(String token, Instant expiresAt, UserResponse user) {
            this(token, "Bearer", expiresAt, user);
        }
    }

    public record LoginResponse(
            String token,
            String tokenType,
            UserResponse user
    ) {
        public LoginResponse(String token, UserResponse user) {
            this(token, "Bearer", user);
        }
    }
}
