package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.ReconciliationRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReconciliationJpaRepository extends JpaRepository<ReconciliationRecordEntity, UUID> {
}
