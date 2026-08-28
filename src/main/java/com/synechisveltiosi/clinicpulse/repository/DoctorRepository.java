package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.Doctor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID>, JpaSpecificationExecutor<Doctor> {

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndUuidNot(String licenseNumber, UUID uuid);

    Optional<Doctor> findByLicenseNumber(String licenseNumber);

    List<Doctor> findBySpecializationIgnoreCase(String specialization);

    Optional<Doctor> findByUser(User user);

    @Query("SELECT d FROM Doctor d WHERE d.user.uuid = :userUuid")
    Optional<Doctor> findByUser_Uuid(UUID userUuid);

    boolean existsByUser(User user);

    boolean existsByUser_Uuid(UUID userUuid);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Doctor d where d.uuid = :id")
    Optional<Doctor> findByIdForUpdate(@Param("id") UUID id);
}
