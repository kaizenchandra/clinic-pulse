package com.synechisveltiosi.clinicpulse.payment.application;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentAttemptEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.ReconciliationRecordEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentAttemptJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.ReconciliationJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatePolicy;
import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatePolicy;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatus;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentReconciliationService {
    private final PaymentAttemptJpaRepository attempts;
    private final PaymentJpaRepository payments;
    private final ReconciliationJpaRepository records;
    private final PaymentGateway gateway;
    private final PaymentProperties properties;
    private final TransactionTemplate tx;
    private final OutboxService outbox;

    public void reconcileBatch(String correlation) {
        List<PaymentAttemptEntity> claimed = tx.execute(s -> attempts.claimForReconciliation(Instant.now().minus(properties.reconciliationAge()), properties.batchSize()));
        for (var a : claimed) reconcile(a, correlation);
    }

    public void reconcile(PaymentAttemptEntity a, String correlation) {
        PaymentGateway.AttemptResult result;
        try {
            PaymentEntity p = payments.findById(a.getPaymentId()).orElseThrow();
            result = gateway.getPaymentStatus(p.getPaymentReference(), a.getProviderOrderId(), a.getProviderIdempotencyKey());
        } catch (Exception e) {
            record(a, "ERROR", "Provider status query failed", correlation);
            return;
        }
        tx.executeWithoutResult(s -> {
            PaymentAttemptEntity current = attempts.findById(a.getId()).orElseThrow();
            PaymentEntity p = payments.lockById(current.getPaymentId()).orElseThrow();
            if (current.getStatus().mayStillSucceed() && result.status() != current.getStatus()) {
                AttemptStatePolicy.requireTransition(current.getStatus(), result.status());
                current.setStatus(result.status());
                if (result.status() == AttemptStatus.SUCCEEDED) {
                    p.setAmountPaidMinor(p.getAmountMinor());
                    p.setPaidAt(Instant.now());
                    PaymentStatus target = (p.getStatus() == PaymentStatus.EXPIRED || p.getStatus() == PaymentStatus.CANCELLED) ? PaymentStatus.REVIEW_REQUIRED : PaymentStatus.PAID;
                    PaymentStatePolicy.requireTransition(p.getStatus(), target);
                    p.setStatus(target);
                    outbox.append(target == PaymentStatus.PAID ? "PaymentSucceeded" : "PaymentReviewRequired", p.getId(), p.getAppointmentId(), "{}", correlation, current.getId().toString());
                }
                current.setUpdatedAt(Instant.now());
                p.setUpdatedAt(Instant.now());
                attempts.save(current);
                payments.save(p);
            }
            records.save(ReconciliationRecordEntity.builder().id(UUID.randomUUID()).aggregateId(current.getId()).aggregateType("ATTEMPT").outcome(result.status().name()).detail("Authoritative provider status query").reconciledAt(Instant.now()).correlationId(correlation).build());
        });
    }

    private void record(PaymentAttemptEntity a, String outcome, String detail, String correlation) {
        tx.executeWithoutResult(s -> records.save(ReconciliationRecordEntity.builder().id(UUID.randomUUID()).aggregateId(a.getId()).aggregateType("ATTEMPT").outcome(outcome).detail(detail).reconciledAt(Instant.now()).correlationId(correlation).build()));
    }
}
