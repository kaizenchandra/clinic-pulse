package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_audit_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAuditEventEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID paymentId;
    @Column(nullable = false, length = 60)
    private String eventType;
    @Column(nullable = false, length = 100)
    private String actor;
    @Column(nullable = false, columnDefinition = "text")
    private String details;
    @Column(nullable = false)
    private Instant occurredAt;
    @Column(nullable = false, length = 100)
    private String correlationId;
}
