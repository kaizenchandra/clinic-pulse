package com.synechisveltiosi.clinicpulse.api.payment;

import com.synechisveltiosi.clinicpulse.payment.domain.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class PaymentApi {
    private PaymentApi() {
    }

    public record CreatePaymentRequest(
            @NotNull PaymentTiming paymentTiming,
            @NotNull PaymentMethod paymentMethod,
            @NotNull UpiMode upiMode,
            URI returnUrl
    ) {
    }

    public record CreateAttemptRequest(@NotNull UpiMode upiMode, URI returnUrl) {
    }

    public record MoneyDto(
            @NotNull @Positive BigDecimal value,
            @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency
    ) {
    }

    public record CreateRefundRequest(
            @NotNull @Valid MoneyDto amount,
            @NotBlank @Size(max = 200) String reason
    ) {
    }

    public record AttemptResponse(
            UUID id, int attemptNumber, AttemptStatus status, UpiMode upiMode,
            URI actionUrl, String qrPayload, Instant expiresAt
    ) {
    }

    public record PaymentResponse(
            UUID id, String paymentReference, UUID appointmentId,
            MoneyDto amount, MoneyDto amountPaid, MoneyDto amountRefunded,
            PaymentTiming paymentTiming, PaymentStatus status,
            AttemptResponse attempt, Instant dueAt, Instant paidAt,
            Instant createdAt, String pollingUrl
    ) {
    }

    public record PaymentSummary(
            UUID id, String paymentReference, UUID appointmentId,
            MoneyDto amount, PaymentTiming paymentTiming, PaymentStatus status, Instant createdAt
    ) {
    }

    public record RefundResponse(
            UUID id, UUID paymentId, MoneyDto amount, String reason,
            RefundStatus status, Instant createdAt, Instant completedAt
    ) {
    }

    public record PaymentPage(List<PaymentSummary> content, int page, int size, long totalElements) {
    }
}
