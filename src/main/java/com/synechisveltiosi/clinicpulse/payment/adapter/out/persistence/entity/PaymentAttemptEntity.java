package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentMethod;
import com.synechisveltiosi.clinicpulse.payment.domain.model.UpiMode;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_attempts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentAttemptEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID paymentId;
    @Column(nullable = false)
    private int attemptNumber;
    @Column(nullable = false, length = 40)
    private String provider;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private PaymentMethod paymentMethod;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private UpiMode upiMode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private AttemptStatus status;
    private String providerOrderId;
    private String providerPaymentId;
    @Column(nullable = false, length = 100)
    private String providerIdempotencyKey;
    private String providerStatus;
    private String providerErrorCode;
    @Column(length = 500)
    private String sanitizedFailureReason;
    private String providerCorrelationId;
    private Instant expiresAt;
    private Instant initiatedAt;
    private Instant completedAt;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Version
    private long version;
}
