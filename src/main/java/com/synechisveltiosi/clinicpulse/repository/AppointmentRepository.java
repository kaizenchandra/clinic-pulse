package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.appointment.Appointment;
import com.synechisveltiosi.clinicpulse.model.enums.AppointmentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.uuid = :id")
    Optional<Appointment> findByIdForUpdate(@Param("id") UUID id);

    List<Appointment> findByDoctor_UuidOrderByScheduledAtAsc(UUID doctorId);

    List<Appointment> findByPatient_UuidOrderByScheduledAtAsc(UUID patientId);

    @Query("""
            select count(a) > 0 from Appointment a
            where a.doctor.uuid = :doctorId
              and a.status in :statuses
              and a.scheduledAt < :requestedEnd
              and a.scheduledEndAt > :requestedStart
            """)
    boolean hasDoctorConflict(
            @Param("doctorId") UUID doctorId,
            @Param("requestedStart") Instant requestedStart,
            @Param("requestedEnd") Instant requestedEnd,
            @Param("statuses") Collection<AppointmentStatus> statuses
    );

    @Query("""
            select count(a) > 0 from Appointment a
            where a.status in :statuses
              and a.uuid <> :excludedId
              and (a.doctor.uuid = :doctorId or a.patient.uuid = :patientId)
              and a.scheduledAt < :requestedEnd
              and a.scheduledEndAt > :requestedStart
            """)
    boolean hasConflictingAppointment(
            @Param("doctorId") UUID doctorId,
            @Param("patientId") UUID patientId,
            @Param("requestedStart") Instant requestedStart,
            @Param("requestedEnd") Instant requestedEnd,
            @Param("statuses") Collection<AppointmentStatus> statuses,
            @Param("excludedId") UUID excludedId
    );
}
