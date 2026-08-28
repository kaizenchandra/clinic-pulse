package com.synechisveltiosi.clinicpulse.controller;

import com.synechisveltiosi.clinicpulse.api.account.UserApi;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.AuthResponse;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.UserResponse;
import com.synechisveltiosi.clinicpulse.api.doctor.DoctorApi;
import com.synechisveltiosi.clinicpulse.api.doctor.DoctorApi.DoctorResponse;
import com.synechisveltiosi.clinicpulse.service.DoctorService;
import com.synechisveltiosi.clinicpulse.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Slf4j
@Validated
@RestController
@RequestMapping({"/api/v1/account"})
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final DoctorService doctorService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserApi.UserRegisterRequest request) {
        log.info("REST request to register user: {}", request.username());
        AuthResponse response = userService.register(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/users/{id}")
                .buildAndExpand(response.user().uuid())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PostMapping("/{userId}/doctor")
    public ResponseEntity<DoctorResponse> registerDoctorForUser(
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody DoctorApi.DoctorRequest request
    ) {
        log.info("REST request to register doctor for user ID: {}", userId);
        DoctorResponse response = doctorService.registerDoctor(userId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/doctors/{id}")
                .buildAndExpand(response.uuid())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody UserApi.UserLoginRequest request) {
        log.info("REST request to login user: {}", request.username());
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("id") UUID id) {
        log.info("REST request to get user by ID: {}", id);
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("REST request to get all users");
        return ResponseEntity.ok(userService.getAllUsers());
    }
}
