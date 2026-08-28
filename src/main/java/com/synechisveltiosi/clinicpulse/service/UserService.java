package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.account.UserApi.AuthResponse;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserLoginRequest;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserRegisterRequest;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserResponse;
import com.synechisveltiosi.clinicpulse.exception.DuplicateResourceException;
import com.synechisveltiosi.clinicpulse.exception.InvalidCredentialsException;
import com.synechisveltiosi.clinicpulse.exception.ResourceNotFoundException;
import com.synechisveltiosi.clinicpulse.mapper.UserMapper;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    @Transactional
    public AuthResponse register(UserRegisterRequest request) {
        log.info("Registering user with username: {} and email: {}", request.username(), request.email());

        if (userRepository.existsByUsernameIgnoreCase(request.username().trim())) {
            throw new DuplicateResourceException("Username '" + request.username() + "' is already taken");
        }

        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new DuplicateResourceException("Email '" + request.email() + "' is already registered");
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User user = userMapper.toEntity(request, encodedPassword);
        User savedUser = userRepository.save(user);
        log.info("Successfully registered user with ID: {}", savedUser.getUuid());

        JwtTokenService.TokenDetails token = jwtTokenService.generateToken(savedUser);
        return userMapper.toAuthResponse(savedUser, token.token(), token.expiresAt());
    }

    public AuthResponse login(UserLoginRequest request) {
        log.info("Authenticating user with identifier: {}", request.username());

        String identifier = request.username().trim();
        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(identifier, request.password())
            );
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        User user = userRepository.findByUsernameIgnoreCase(identifier)
                .or(() -> userRepository.findByEmailIgnoreCase(identifier))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        log.info("Successfully authenticated user with ID: {}", user.getUuid());
        JwtTokenService.TokenDetails token = jwtTokenService.generateToken(user);
        return userMapper.toAuthResponse(user, token.token(), token.expiresAt());
    }

    public UserResponse getUserById(UUID uuid) {
        log.info("Fetching user with ID: {}", uuid);
        User user = userRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + uuid));
        return userMapper.toResponse(user);
    }

    public UserResponse getUserByUsername(String username) {
        log.info("Fetching user with username: {}", username);
        User user = userRepository.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return userMapper.toResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

}
