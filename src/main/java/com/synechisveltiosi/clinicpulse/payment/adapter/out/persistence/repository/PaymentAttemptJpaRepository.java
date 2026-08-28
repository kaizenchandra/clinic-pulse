package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentAttemptEntity;
import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentAttemptJpaRepository extends JpaRepository<PaymentAttemptEntity, UUID> {
    List<PaymentAttemptEntity> findByPaymentIdOrderByAttemptNumberDesc(UUID paymentId);

    Optional<PaymentAttemptEntity> findFirstByPaymentIdOrderByAttemptNumberDesc(UUID paymentId);

    Optional<PaymentAttemptEntity> findByProviderAndProviderPaymentId(String provider, String providerPaymentId);

    Optional<PaymentAttemptEntity> findByProviderAndProviderOrderId(String provider, String providerOrderId);

    boolean existsByPaymentIdAndStatusIn(UUID paymentId, Collection<AttemptStatus> statuses);

    @Query(value = "select * from payment_attempts where status in ('SUBMISSION_UNKNOWN','PENDING','AUTHORIZED') and updated_at < :before order by updated_at for update skip locked limit :limit", nativeQuery = true)
    List<PaymentAttemptEntity> claimForReconciliation(@Param("before") Instant before, @Param("limit") int limit);

    @Query(value = "select * from payment_attempts where status='PENDING' and expires_at < :now order by expires_at for update skip locked limit :limit", nativeQuery = true)
    List<PaymentAttemptEntity> claimExpired(@Param("now") Instant now, @Param("limit") int limit);
}
