package com.synechisveltiosi.clinicpulse.payment.application;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentAttemptJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatus;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PaymentExpiryService {
    private final PaymentAttemptJpaRepository attempts;
    private final PaymentJpaRepository payments;
    private final PaymentProperties p;
    private final OutboxService outbox;

    @Transactional
    public void expireBatch(String correlation) {
        for (var a : attempts.claimExpired(Instant.now(), p.batchSize())) {
            if (a.getStatus() != AttemptStatus.PENDING) continue;
            a.setStatus(AttemptStatus.EXPIRED);
            a.setCompletedAt(Instant.now());
            a.setUpdatedAt(Instant.now());
            PaymentEntity payment = payments.lockById(a.getPaymentId()).orElseThrow();
            if (payment.getStatus() == PaymentStatus.PAYMENT_PENDING) {
                payment.setStatus(PaymentStatus.EXPIRED);
                payment.setUpdatedAt(Instant.now());
                outbox.append("PaymentExpired", payment.getId(), payment.getAppointmentId(), "{}", correlation, a.getId().toString());
            }
            attempts.save(a);
            payments.save(payment);
        }
    }
}
