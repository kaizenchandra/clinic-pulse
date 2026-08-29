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
import com.synechisveltiosi.clinicpulse.model.enums.Role;
import com.synechisveltiosi.clinicpulse.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenService jwtTokenService;

    @InjectMocks
    private UserService userService;

    private User sampleUser;
    private UserRegisterRequest sampleUserRegisterRequest;
    private UserLoginRequest sampleUserLoginRequest;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        sampleUser = User.builder()
                .uuid(userId)
                .username("john_doe")
                .email("john.doe@example.com")
                .password("encoded_pass")
                .firstName("John")
                .lastName("Doe")
                .role(Role.USER)
                .enabled(true)
                .createdAt(Instant.now())
                .build();

        sampleUserRegisterRequest = new UserRegisterRequest(
                "john_doe",
                "john.doe@example.com",
                "plain_password",
                "John",
                "Doe",
                "USER"
        );

        sampleUserLoginRequest = new UserLoginRequest("john_doe", "plain_password");
    }

    @Test
    @DisplayName("register creates user, encodes password and returns AuthResponse")
    void register_success() {
        when(userRepository.existsByUsernameIgnoreCase("john_doe")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plain_password")).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(jwtTokenService.generateToken(sampleUser))
                .thenReturn(new JwtTokenService.TokenDetails("token-123", Instant.now().plusSeconds(3600)));

        AuthResponse response = userService.register(sampleUserRegisterRequest);

        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("john_doe", response.user().username());
        assertEquals("john.doe@example.com", response.user().email());
        assertEquals("John", response.user().firstName());
        assertEquals("Doe", response.user().lastName());
        assertEquals("USER", response.user().role());

        verify(passwordEncoder).encode("plain_password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("register throws DuplicateResourceException when username exists")
    void register_duplicateUsername_throwsException() {
        when(userRepository.existsByUsernameIgnoreCase("john_doe")).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class,
                () -> userService.register(sampleUserRegisterRequest));
        assertTrue(ex.getMessage().contains("Username 'john_doe' is already taken"));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register throws DuplicateResourceException when email exists")
    void register_duplicateEmail_throwsException() {
        when(userRepository.existsByUsernameIgnoreCase("john_doe")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class,
                () -> userService.register(sampleUserRegisterRequest));
        assertTrue(ex.getMessage().contains("Email 'john.doe@example.com' is already registered"));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("login authenticates user by username and returns AuthResponse")
    void login_byUsername_success() {
        when(userRepository.findByUsernameIgnoreCase("john_doe")).thenReturn(Optional.of(sampleUser));
        when(jwtTokenService.generateToken(sampleUser))
                .thenReturn(new JwtTokenService.TokenDetails("token-123", Instant.now().plusSeconds(3600)));

        AuthResponse response = userService.login(sampleUserLoginRequest);

        assertNotNull(response);
        assertNotNull(response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("john_doe", response.user().username());
    }

    @Test
    @DisplayName("login authenticates user by email and returns AuthResponse")
    void login_byEmail_success() {
        UserLoginRequest emailLogin = new UserLoginRequest("john.doe@example.com", "plain_password");
        when(userRepository.findByUsernameIgnoreCase("john.doe@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("john.doe@example.com")).thenReturn(Optional.of(sampleUser));
        when(jwtTokenService.generateToken(sampleUser))
                .thenReturn(new JwtTokenService.TokenDetails("token-123", Instant.now().plusSeconds(3600)));

        AuthResponse response = userService.login(emailLogin);

        assertNotNull(response);
        assertEquals("john_doe", response.user().username());
    }

    @Test
    @DisplayName("login throws InvalidCredentialsException when user not found")
    void login_userNotFound_throwsException() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        UserLoginRequest req = new UserLoginRequest("unknown", "password");
        assertThrows(InvalidCredentialsException.class, () -> userService.login(req));
    }

    @Test
    @DisplayName("login throws InvalidCredentialsException when password does not match")
    void login_wrongPassword_throwsException() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        UserLoginRequest req = new UserLoginRequest("john_doe", "wrong_password");
        assertThrows(InvalidCredentialsException.class, () -> userService.login(req));
    }

    @Test
    @DisplayName("login throws InvalidCredentialsException when user is disabled")
    void login_disabledUser_throwsException() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new DisabledException("User is disabled"));

        assertThrows(InvalidCredentialsException.class, () -> userService.login(sampleUserLoginRequest));
    }

    @Test
    @DisplayName("getUserById returns UserResponse when found")
    void getUserById_found() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(sampleUser));

        UserResponse response = userService.getUserById(userId);

        assertNotNull(response);
        assertEquals(userId, response.uuid());
        assertEquals("john_doe", response.username());
    }

    @Test
    @DisplayName("getUserById throws ResourceNotFoundException when not found")
    void getUserById_notFound_throwsException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(userId));
    }

    @Test
    @DisplayName("getAllUsers returns list of UserResponses")
    void getAllUsers_returnsList() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<UserResponse> list = userService.getAllUsers();

        assertEquals(1, list.size());
        assertEquals("john_doe", list.get(0).username());
    }
}
