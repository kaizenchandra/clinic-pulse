package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.doctor.Education;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EducationRepository extends JpaRepository<Education, UUID> {
    List<Education> findByDoctor_Uuid(UUID doctorUuid);
}
