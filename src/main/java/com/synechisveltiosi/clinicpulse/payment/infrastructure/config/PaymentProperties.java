package com.synechisveltiosi.clinicpulse.payment.infrastructure.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Set;

@Validated
@ConfigurationProperties("payment")
public record PaymentProperties(
        @NotBlank String currency, @NotNull Duration reservationDuration, @NotNull Duration attemptTtl,
        @Min(1) int batchSize, @NotNull Duration reconciliationAge, @NotEmpty Set<String> allowedReturnOrigins,
        @Valid @NotNull Gateway gateway, @Valid @NotNull Appointment appointment) {
    public record Gateway(@NotBlank String mode, @NotBlank String provider, @NotBlank String merchantId,
                          URI baseUrl, String apiKey, @NotEmpty List<String> webhookSecrets,
                          @NotNull Duration connectTimeout, @NotNull Duration responseTimeout) {
    }

    public record Appointment(@NotNull URI baseUrl, @NotBlank String serviceToken) {
    }
}
