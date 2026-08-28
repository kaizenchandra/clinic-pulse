package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEventEntity {
    @Id
    private UUID id;
    @Column(nullable = false, length = 80)
    private String eventType;
    @Column(nullable = false)
    private int eventVersion;
    @Column(nullable = false)
    private UUID aggregateId;
    private UUID appointmentId;
    @Column(nullable = false, columnDefinition = "text")
    private String payload;
    @Column(nullable = false, length = 100)
    private String correlationId;
    private String causationId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;
    @Column(nullable = false)
    private int attempts;
    @Column(nullable = false, updatable = false)
    private Instant occurredAt;
    private Instant publishedAt;
    private Instant nextAttemptAt;
    @Column(length = 500)
    private String lastError;

    public enum Status {PENDING, PUBLISHING, PUBLISHED, FAILED, QUARANTINED}
}
