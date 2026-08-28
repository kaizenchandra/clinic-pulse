package com.synechisveltiosi.clinicpulse.payment.application.port.out;

import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.Money;
import com.synechisveltiosi.clinicpulse.payment.domain.model.RefundStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.UpiMode;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

public interface PaymentGateway {
    AttemptResult createPaymentAttempt(CreateAttemptCommand command);

    AttemptResult getPaymentStatus(String paymentReference, String providerOrderId, String idempotencyKey);

    AttemptResult cancelPayment(String providerOrderId, String idempotencyKey);

    RefundResult createRefund(RefundCommand command);

    RefundResult getRefundStatus(String providerRefundId, String idempotencyKey);

    WebhookEvent verifyAndParseWebhook(byte[] rawPayload, String signature, String timestamp);

    String provider();

    record CreateAttemptCommand(String paymentReference, UUID attemptId, String idempotencyKey, Money amount,
                                Instant expiresAt, UpiMode upiMode, URI returnUrl, String correlationId) {
    }

    record AttemptResult(AttemptStatus status, String providerOrderId, String providerPaymentId,
                         String providerStatus, URI actionUrl, String qrPayload, String correlationId) {
    }

    record RefundCommand(String paymentReference, String refundReference, String idempotencyKey, Money amount,
                         String reason, String correlationId) {
    }

    record RefundResult(RefundStatus status, String providerRefundId, String providerStatus) {
    }

    record WebhookEvent(String eventId, String paymentReference, String providerOrderId, String providerPaymentId,
                        AttemptStatus attemptStatus, Long amountMinor, String currency, String merchantId,
                        Instant occurredAt) {
    }
}
