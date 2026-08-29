package com.synechisveltiosi.clinicpulse.api.verification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.Instant;

public final class VerificationApi {
    private VerificationApi() {
    }

    public enum DeliveryChannel { SMS, EMAIL }

    public record MobileOtpRequest(
            @NotBlank(message = "Mobile number is required")
            @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Mobile number must use E.164 format")
            String mobileNumber,
            DeliveryChannel deliveryChannel
    ) {
        public MobileOtpRequest {
            deliveryChannel = deliveryChannel == null ? DeliveryChannel.SMS : deliveryChannel;
        }
    }

    public record OtpVerificationRequest(
            @NotBlank(message = "OTP is required")
            @Pattern(regexp = "^\\d{6}$", message = "OTP must contain exactly 6 digits")
            String otp
    ) {
    }

    public record OtpIssuedResponse(String message, Instant expiresAt, int resendAfterSeconds) {
    }

    public record VerificationResponse(String type, boolean verified, String destination) {
    }
}
