package com.synechisveltiosi.clinicpulse.controller;

import com.synechisveltiosi.clinicpulse.api.verification.VerificationApi.*;
import com.synechisveltiosi.clinicpulse.model.enums.VerificationType;
import com.synechisveltiosi.clinicpulse.service.VerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/verifications")
@RequiredArgsConstructor
public class VerificationController {
    private final VerificationService service;

    @PostMapping("/email/otp")
    public ResponseEntity<OtpIssuedResponse> requestEmailOtp(Authentication authentication) {
        return ResponseEntity.accepted().body(service.requestEmailOtp(authentication));
    }

    @PostMapping("/email/verify")
    public VerificationResponse verifyEmail(Authentication authentication,
            @Valid @RequestBody OtpVerificationRequest request) {
        return service.verify(authentication, VerificationType.EMAIL, request.otp());
    }

    @PostMapping("/mobile/otp")
    public ResponseEntity<OtpIssuedResponse> requestMobileOtp(Authentication authentication,
            @Valid @RequestBody MobileOtpRequest request) {
        return ResponseEntity.accepted().body(service.requestMobileOtp(authentication, request));
    }

    @PostMapping("/mobile/verify")
    public VerificationResponse verifyMobile(Authentication authentication,
            @Valid @RequestBody OtpVerificationRequest request) {
        return service.verify(authentication, VerificationType.MOBILE, request.otp());
    }
}
