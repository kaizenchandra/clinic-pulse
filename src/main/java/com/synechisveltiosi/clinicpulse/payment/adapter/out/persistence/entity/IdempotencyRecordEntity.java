package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_records")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdempotencyRecordEntity {
    @Id
    private UUID id;
    @Column(nullable = false, length = 100)
    private String principalScope;
    @Column(nullable = false, length = 80)
    private String operationName;
    @Column(nullable = false, length = 120)
    private String idempotencyKey;
    @Column(nullable = false, length = 64)
    private String requestHash;
    private UUID resourceId;
    private Integer httpStatus;
    @Column(columnDefinition = "text")
    private String responseBody;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ProcessingStatus processingStatus;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant expiresAt;

    public enum ProcessingStatus {PROCESSING, COMPLETED, FAILED}
}
