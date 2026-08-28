package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OutboxJpaRepository extends JpaRepository<OutboxEventEntity, UUID> {
    @Query(value = "select * from outbox_events where status in ('PENDING','FAILED') and (next_attempt_at is null or next_attempt_at<=:now) order by occurred_at for update skip locked limit :limit", nativeQuery = true)
    List<OutboxEventEntity> claimBatch(@Param("now") Instant now, @Param("limit") int limit);

    long countByStatusIn(Collection<OutboxEventEntity.Status> statuses);

    Optional<OutboxEventEntity> findFirstByStatusInOrderByOccurredAt(Collection<OutboxEventEntity.Status> statuses);
}
