package com.synechisveltiosi.clinicpulse.payment.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentAttemptEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.ProviderWebhookEventEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentAttemptJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.WebhookEventJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatePolicy;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatus;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebhookProcessingService {
    private final WebhookEventJpaRepository webhooks;
    private final PaymentAttemptJpaRepository attempts;
    private final PaymentJpaRepository payments;
    private final PaymentGateway gateway;
    private final PaymentProperties properties;
    private final OutboxService outbox;
    private final ObjectMapper mapper;

    @Transactional
    public UUID accept(String provider, byte[] raw, String signature, String timestamp) {
        if (raw.length > 262_144) throw new IllegalArgumentException("Webhook payload exceeds 256 KiB");
        if (!gateway.provider().equalsIgnoreCase(provider))
            throw new IllegalArgumentException("Unsupported payment provider");
        var event = gateway.verifyAndParseWebhook(raw, signature, timestamp);
        var existing = webhooks.findByProviderAndEventId(provider, event.eventId());
        if (existing.isPresent()) return existing.get().getId();
        String normalized;
        try {
            normalized = mapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot store normalized webhook", e);
        }
        ProviderWebhookEventEntity row = ProviderWebhookEventEntity.builder().id(UUID.randomUUID()).provider(provider).eventId(event.eventId()).payloadHash(sha(raw)).encryptedPayload(normalized).processingStatus(ProviderWebhookEventEntity.Status.RECEIVED).retryCount(0).receivedAt(Instant.now()).build();
        try {
            webhooks.saveAndFlush(row);
        } catch (DataIntegrityViolationException e) {
            return webhooks.findByProviderAndEventId(provider, event.eventId()).orElseThrow().getId();
        }
        return row.getId();
    }

    @Async
    public void processAsync(UUID id) {
        process(id);
    }

    @Transactional
    public void process(UUID id) {
        ProviderWebhookEventEntity row = webhooks.findById(id).orElseThrow();
        if (row.getProcessingStatus() == ProviderWebhookEventEntity.Status.PROCESSED) return;
        row.setProcessingStatus(ProviderWebhookEventEntity.Status.PROCESSING);
        try {
            var event = mapper.readValue(row.getEncryptedPayload(), PaymentGateway.WebhookEvent.class);
            apply(event, row);
            row.setProcessingStatus(ProviderWebhookEventEntity.Status.PROCESSED);
            row.setProcessedAt(Instant.now());
            row.setEncryptedPayload(null);
        } catch (Exception e) {
            row.setProcessingStatus(ProviderWebhookEventEntity.Status.FAILED);
            row.setRetryCount(row.getRetryCount() + 1);
            row.setSanitizedFailure("Webhook processing failed");
        }
        webhooks.save(row);
    }

    private void apply(PaymentGateway.WebhookEvent event, ProviderWebhookEventEntity row) {
        PaymentAttemptEntity a = Optional.ofNullable(event.providerPaymentId()).flatMap(x -> attempts.findByProviderAndProviderPaymentId(row.getProvider(), x)).or(() -> Optional.ofNullable(event.providerOrderId()).flatMap(x -> attempts.findByProviderAndProviderOrderId(row.getProvider(), x))).orElseThrow(() -> new IllegalStateException("Unknown provider reference"));
        PaymentEntity p = payments.lockById(a.getPaymentId()).orElseThrow();
        boolean mismatch = event.amountMinor() != null && (event.amountMinor() != p.getAmountMinor() || !p.getCurrency().equals(event.currency())) || event.merchantId() != null && !properties.gateway().merchantId().equals(event.merchantId());
        if (mismatch) {
            transitionPayment(p, PaymentStatus.REVIEW_REQUIRED);
            outbox.append("PaymentReviewRequired", p.getId(), p.getAppointmentId(), "{}", "webhook:" + row.getEventId(), row.getEventId());
            return;
        }
        if (event.attemptStatus() == AttemptStatus.SUCCEEDED && a.getStatus() != AttemptStatus.SUCCEEDED) {
            if (a.getStatus().mayStillSucceed()) a.setStatus(AttemptStatus.SUCCEEDED);
            p.setAmountPaidMinor(p.getAmountMinor());
            p.setPaidAt(event.occurredAt());
            if (p.getStatus() == PaymentStatus.EXPIRED || p.getStatus() == PaymentStatus.CANCELLED)
                transitionPayment(p, PaymentStatus.REVIEW_REQUIRED);
            else transitionPayment(p, PaymentStatus.PAID);
            outbox.append(p.getStatus() == PaymentStatus.PAID ? "PaymentSucceeded" : "PaymentReviewRequired", p.getId(), p.getAppointmentId(), "{}", "webhook:" + row.getEventId(), row.getEventId());
        } else if (event.attemptStatus() == AttemptStatus.FAILED && a.getStatus().mayStillSucceed()) {
            a.setStatus(AttemptStatus.FAILED);
            if (p.getStatus() == PaymentStatus.PAYMENT_PENDING) transitionPayment(p, PaymentStatus.FAILED);
            outbox.append("PaymentFailed", p.getId(), p.getAppointmentId(), "{}", "webhook:" + row.getEventId(), row.getEventId());
        }
        a.setProviderPaymentId(event.providerPaymentId());
        a.setProviderStatus(event.attemptStatus().name());
        a.setCompletedAt(Instant.now());
        a.setUpdatedAt(Instant.now());
        p.setUpdatedAt(Instant.now());
        attempts.save(a);
        payments.save(p);
    }

    private void transitionPayment(PaymentEntity p, PaymentStatus target) {
        PaymentStatePolicy.requireTransition(p.getStatus(), target);
        p.setStatus(target);
    }

    private String sha(byte[] raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
