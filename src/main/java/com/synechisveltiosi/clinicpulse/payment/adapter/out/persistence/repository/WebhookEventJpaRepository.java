package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.ProviderWebhookEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WebhookEventJpaRepository extends JpaRepository<ProviderWebhookEventEntity, UUID> {
    Optional<ProviderWebhookEventEntity> findByProviderAndEventId(String provider, String eventId);

    List<ProviderWebhookEventEntity> findTop100ByProcessingStatusOrderByReceivedAt(ProviderWebhookEventEntity.Status status);
}
