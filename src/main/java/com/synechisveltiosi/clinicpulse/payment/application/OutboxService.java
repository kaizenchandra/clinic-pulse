package com.synechisveltiosi.clinicpulse.payment.application;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.OutboxEventEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.OutboxJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxJpaRepository repo;

    public void append(String type, UUID aggregate, UUID appointment, String payload, String correlation, String causation) {
        repo.save(OutboxEventEntity.builder().id(UUID.randomUUID()).eventType(type).eventVersion(1).aggregateId(aggregate).appointmentId(appointment).payload(payload).correlationId(correlation).causationId(causation).status(OutboxEventEntity.Status.PENDING).attempts(0).occurredAt(Instant.now()).build());
    }
}
