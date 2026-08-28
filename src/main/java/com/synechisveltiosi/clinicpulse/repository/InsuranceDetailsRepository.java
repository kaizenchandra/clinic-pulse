package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.doctor.InsuranceDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InsuranceDetailsRepository extends JpaRepository<InsuranceDetails, UUID> {
    List<InsuranceDetails> findByDoctor_Uuid(UUID doctorUuid);
}
