package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.patient.Patient;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByUser_Uuid(UUID userId);

    boolean existsByUser_Uuid(UUID userId);

    boolean existsByMedicalRecordNumberIgnoreCase(String medicalRecordNumber);

    boolean existsByMedicalRecordNumberIgnoreCaseAndUuidNot(String medicalRecordNumber, UUID uuid);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Patient p where p.uuid = :id")
    Optional<Patient> findByIdForUpdate(@Param("id") UUID id);
}
