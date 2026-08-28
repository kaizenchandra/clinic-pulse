package com.synechisveltiosi.clinicpulse.payment.application;

import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.CreateRefundRequest;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.MoneyDto;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.RefundResponse;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway.GatewayException;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.RefundEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.RefundJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.domain.model.Money;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.RefundStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundApplicationService {
    private final PaymentJpaRepository payments;
    private final RefundJpaRepository refunds;
    private final PaymentAuthorizationService authz;
    private final PaymentGateway gateway;
    private final TransactionTemplate tx;

    public RefundResponse create(UUID paymentId, CreateRefundRequest request, String key, String correlation, Authentication auth) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("Idempotency-Key is required");
        Money amount = Money.fromMajor(request.amount().value(), request.amount().currency());
        String providerKey = "refund:" + paymentId + ":" + key;
        RefundEntity existing = refunds.findByProviderIdempotencyKey(providerKey).orElse(null);
        if (existing != null) {
            if (existing.getAmountMinor() != amount.minor() || !existing.getCurrency().equals(amount.currency()) || !existing.getReason().equals(request.reason().trim()))
                throw PaymentException.conflict("IDEMPOTENCY_KEY_REUSED", "Refund idempotency key was reused with a different request");
            return response(existing);
        }
        RefundEntity refund = tx.execute(s -> {
            PaymentEntity p = payments.lockById(paymentId).orElseThrow(() -> PaymentException.notFound("Payment not found"));
            authz.requireRefund(p, auth);
            RefundEntity replay = refunds.findByProviderIdempotencyKey(providerKey).orElse(null);
            if (replay != null) return replay;
            if (!(p.getStatus() == PaymentStatus.PAID || p.getStatus() == PaymentStatus.PARTIALLY_REFUNDED))
                throw PaymentException.conflict("PAYMENT_NOT_CAPTURED", "Refunds require a captured payment");
            if (!p.getCurrency().equals(amount.currency()))
                throw new IllegalArgumentException("Refund currency mismatch");
            long reserved = refunds.reservedRefundMinor(paymentId, List.of(RefundStatus.CREATED, RefundStatus.PENDING, RefundStatus.SUBMISSION_UNKNOWN, RefundStatus.SUCCEEDED));
            if (Math.addExact(reserved, amount.minor()) > p.getAmountPaidMinor())
                throw PaymentException.conflict("REFUND_LIMIT_EXCEEDED", "Refund total exceeds captured amount");
            Instant now = Instant.now();
            return refunds.save(RefundEntity.builder().id(UUID.randomUUID()).paymentId(paymentId).refundReference("REF-" + UUID.randomUUID().toString().substring(0, 18).toUpperCase()).amountMinor(amount.minor()).currency(amount.currency()).reason(request.reason().trim()).status(RefundStatus.CREATED).providerIdempotencyKey(providerKey).createdAt(now).updatedAt(now).build());
        });
        try {
            var result = gateway.createRefund(new PaymentGateway.RefundCommand(payments.findById(paymentId).orElseThrow().getPaymentReference(), refund.getRefundReference(), refund.getProviderIdempotencyKey(), amount, refund.getReason(), correlation));
            tx.executeWithoutResult(s -> {
                refund.setStatus(result.status());
                refund.setProviderRefundId(result.providerRefundId());
                refund.setProviderStatus(result.providerStatus());
                refund.setUpdatedAt(Instant.now());
                refunds.save(refund);
            });
        } catch (GatewayException e) {
            tx.executeWithoutResult(s -> {
                refund.setStatus(e.isAmbiguous() ? RefundStatus.SUBMISSION_UNKNOWN : RefundStatus.FAILED);
                refund.setSanitizedFailureReason(e.isAmbiguous() ? "Provider outcome unknown" : "Provider rejected refund");
                refund.setUpdatedAt(Instant.now());
                refunds.save(refund);
            });
        }
        return response(refund);
    }

    public List<RefundResponse> list(UUID paymentId, Authentication auth) {
        PaymentEntity p = payments.findById(paymentId).orElseThrow(() -> PaymentException.notFound("Payment not found"));
        authz.requireRead(p, auth);
        return refunds.findByPaymentId(paymentId).stream().map(this::response).toList();
    }

    private RefundResponse response(RefundEntity r) {
        Money m = new Money(r.getAmountMinor(), r.getCurrency());
        return new RefundResponse(r.getId(), r.getPaymentId(), new MoneyDto(m.major(), m.currency()), r.getReason(), r.getStatus(), r.getCreatedAt(), r.getCompletedAt());
    }
}
