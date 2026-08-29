package com.synechisveltiosi.clinicpulse.mapper;

import com.synechisveltiosi.clinicpulse.api.account.UserApi.AuthResponse;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.LoginResponse;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserRegisterRequest;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserResponse;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRegisterRequest request, String encodedPassword) {
        if (request == null) {
            return null;
        }

        Role role = Role.fromString(request.role());

        return User.builder()
                .username(request.username().trim())
                .email(request.email().trim().toLowerCase())
                .password(encodedPassword)
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .role(role)
                .enabled(true)
                .build();
    }

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.getUuid(),
                user.getUsername(),
                user.getEmail(),
                user.getMobileNumber(),
                user.isEmailVerified(),
                user.isMobileVerified(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole() != null ? user.getRole().name() : Role.USER.name(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }

    public AuthResponse toAuthResponse(User user, String token, java.time.Instant expiresAt) {
        if (user == null) {
            return null;
        }

        return new AuthResponse(
                token,
                expiresAt,
                toResponse(user)
        );
    }

    public LoginResponse toLoginResponse(User user, String token) {
        if (user == null) {
            return null;
        }

        return new LoginResponse(
                token,
                "Bearer",
                toResponse(user)
        );
    }
}
