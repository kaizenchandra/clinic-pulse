package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import com.synechisveltiosi.clinicpulse.payment.domain.model.RefundStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refunds")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID paymentId;
    @Column(nullable = false, unique = true, length = 48)
    private String refundReference;
    @Column(nullable = false)
    private long amountMinor;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false, length = 200)
    private String reason;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private RefundStatus status;
    @Column(nullable = false, length = 100)
    private String providerIdempotencyKey;
    private String providerRefundId;
    private String providerStatus;
    @Column(length = 500)
    private String sanitizedFailureReason;
    private Instant completedAt;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Version
    private long version;
}
