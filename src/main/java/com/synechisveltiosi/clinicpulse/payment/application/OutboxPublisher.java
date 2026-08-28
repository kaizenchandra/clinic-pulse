package com.synechisveltiosi.clinicpulse.payment.application;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.OutboxEventEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.OutboxJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.IntegrationEventPublisher;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxPublisher {
    private final OutboxJpaRepository repo;
    private final IntegrationEventPublisher publisher;
    private final PaymentProperties p;
    private final TransactionTemplate tx;

    public void publishBatch() {
        List<OutboxEventEntity> batch = tx.execute(s -> {
            var rows = repo.claimBatch(Instant.now(), p.batchSize());
            rows.forEach(x -> x.setStatus(OutboxEventEntity.Status.PUBLISHING));
            return repo.saveAll(rows);
        });
        for (var e : batch) {
            try {
                publisher.publish(e.getId(), e.getEventType(), e.getPayload(), e.getCorrelationId());
                tx.executeWithoutResult(s -> {
                    e.setStatus(OutboxEventEntity.Status.PUBLISHED);
                    e.setPublishedAt(Instant.now());
                    repo.save(e);
                });
            } catch (Exception ex) {
                tx.executeWithoutResult(s -> {
                    e.setAttempts(e.getAttempts() + 1);
                    e.setStatus(e.getAttempts() >= 10 ? OutboxEventEntity.Status.QUARANTINED : OutboxEventEntity.Status.FAILED);
                    e.setNextAttemptAt(Instant.now().plusSeconds(Math.min(3600, 1L << Math.min(e.getAttempts(), 10))));
                    e.setLastError("Event publication failed");
                    repo.save(e);
                });
            }
        }
    }
}
