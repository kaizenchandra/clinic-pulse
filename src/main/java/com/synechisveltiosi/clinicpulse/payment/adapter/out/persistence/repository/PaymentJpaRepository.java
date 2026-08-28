package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, UUID> {
    Optional<PaymentEntity> findByPaymentReference(String reference);

    Page<PaymentEntity> findByAppointmentId(UUID appointmentId, Pageable pageable);

    boolean existsByAppointmentIdAndPricingVersionAndStatusIn(UUID appointmentId, String version, Collection<com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PaymentEntity p where p.id=:id")
    Optional<PaymentEntity> lockById(@Param("id") UUID id);
}
