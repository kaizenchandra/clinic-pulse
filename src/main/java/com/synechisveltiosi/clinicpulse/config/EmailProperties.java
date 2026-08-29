package com.synechisveltiosi.clinicpulse.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("clinic-pulse.email")
public record EmailProperties(
        @NotBlank String fromName,
        @NotBlank @Email String fromAddress,
        @Email String replyTo,
        @NotBlank String otpSubject
) {
    public EmailProperties {
        fromName = defaultIfBlank(fromName, "Clinic Pulse");
        fromAddress = defaultIfBlank(fromAddress, "no-reply@clinicpulse.com");
        otpSubject = defaultIfBlank(otpSubject, "Your Clinic Pulse verification code");
    }

    private static String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
