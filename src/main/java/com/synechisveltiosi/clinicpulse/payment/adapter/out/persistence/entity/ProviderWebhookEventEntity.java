package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "provider_webhook_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderWebhookEventEntity {
    @Id
    private UUID id;
    @Column(nullable = false, length = 40)
    private String provider;
    @Column(nullable = false, length = 150)
    private String eventId;
    @Column(nullable = false, length = 64)
    private String payloadHash;
    @Column(columnDefinition = "text")
    private String encryptedPayload;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status processingStatus;
    @Column(nullable = false)
    private int retryCount;
    @Column(length = 500)
    private String sanitizedFailure;
    @Column(nullable = false, updatable = false)
    private Instant receivedAt;
    private Instant processedAt;

    public enum Status {RECEIVED, PROCESSING, PROCESSED, FAILED, QUARANTINED}
}
