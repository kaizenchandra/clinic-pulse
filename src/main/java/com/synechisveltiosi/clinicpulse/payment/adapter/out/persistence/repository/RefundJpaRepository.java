package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.RefundEntity;
import com.synechisveltiosi.clinicpulse.payment.domain.model.RefundStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefundJpaRepository extends JpaRepository<RefundEntity, UUID> {
    List<RefundEntity> findByPaymentId(UUID paymentId);

    Optional<RefundEntity> findByProviderRefundId(String providerRefundId);

    Optional<RefundEntity> findByProviderIdempotencyKey(String providerIdempotencyKey);

    @Query("select coalesce(sum(r.amountMinor),0) from RefundEntity r where r.paymentId=:paymentId and r.status in :statuses")
    long reservedRefundMinor(@Param("paymentId") UUID paymentId, @Param("statuses") Collection<RefundStatus> statuses);
}
