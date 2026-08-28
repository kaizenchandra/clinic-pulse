package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_records")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationRecordEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID aggregateId;
    @Column(nullable = false, length = 20)
    private String aggregateType;
    @Column(nullable = false, length = 30)
    private String outcome;
    @Column(length = 500)
    private String detail;
    @Column(nullable = false)
    private Instant reconciledAt;
    @Column(nullable = false, length = 100)
    private String correlationId;
}
