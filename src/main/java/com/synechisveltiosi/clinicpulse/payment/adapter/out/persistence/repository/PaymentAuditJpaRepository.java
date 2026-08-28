package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentAuditEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentAuditJpaRepository extends JpaRepository<PaymentAuditEventEntity, UUID> {
    List<PaymentAuditEventEntity> findByPaymentIdOrderByOccurredAt(UUID paymentId);
}
