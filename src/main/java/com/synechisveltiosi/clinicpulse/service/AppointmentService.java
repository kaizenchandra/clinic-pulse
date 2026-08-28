package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.appointment.AppointmentApi.AppointmentRequest;
import com.synechisveltiosi.clinicpulse.api.appointment.AppointmentApi.AppointmentResponse;
import com.synechisveltiosi.clinicpulse.exception.DuplicateResourceException;
import com.synechisveltiosi.clinicpulse.exception.ResourceNotFoundException;
import com.synechisveltiosi.clinicpulse.mapper.AppointmentMapper;
import com.synechisveltiosi.clinicpulse.model.entity.appointment.Appointment;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.Doctor;
import com.synechisveltiosi.clinicpulse.model.entity.patient.Patient;
import com.synechisveltiosi.clinicpulse.model.enums.AppointmentStatus;
import com.synechisveltiosi.clinicpulse.repository.AppointmentRepository;
import com.synechisveltiosi.clinicpulse.repository.DoctorRepository;
import com.synechisveltiosi.clinicpulse.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppointmentService {

    private static final int MIN_DURATION_MINUTES = 5;
    private static final int MAX_DURATION_MINUTES = 480;
    private static final Set<AppointmentStatus> BLOCKING_STATUSES =
            Set.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);
    private static final UUID NO_EXCLUDED_APPOINTMENT = new UUID(0L, 0L);
    private static final Sort DEFAULT_SORT = Sort.by(
            Sort.Order.asc("scheduledAt"),
            Sort.Order.asc("uuid")
    );

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentMapper appointmentMapper;
    private final Clock clock;

    @Transactional
    public AppointmentResponse scheduleAppointment(AppointmentRequest request) {
        TimeSlot timeSlot = validateTimeSlot(request.scheduledAt(), request.durationMinutes());
        Doctor doctor = lockDoctor(request.doctorId());
        Patient patient = lockPatient(request.patientId());
        assertParticipantsAvailable(request.doctorId(), request.patientId(), timeSlot, NO_EXCLUDED_APPOINTMENT);

        Appointment saved = appointmentRepository.save(appointmentMapper.toEntity(request, doctor, patient));
        log.info("Scheduled appointment ID: {} for doctor ID: {} and patient ID: {}",
                saved.getUuid(), doctor.getUuid(), patient.getUuid());
        return appointmentMapper.toResponse(saved);
    }

    public AppointmentResponse getAppointment(UUID id) {
        return appointmentMapper.toResponse(findAppointment(id));
    }

    public List<AppointmentResponse> getAppointments(UUID doctorId, UUID patientId) {
        if (doctorId != null && patientId != null) {
            throw new IllegalArgumentException("Use either doctorId or patientId, not both");
        }
        List<Appointment> appointments;
        if (doctorId != null) {
            requireDoctorExists(doctorId);
            appointments = appointmentRepository.findByDoctor_UuidOrderByScheduledAtAsc(doctorId);
        } else if (patientId != null) {
            requirePatientExists(patientId);
            appointments = appointmentRepository.findByPatient_UuidOrderByScheduledAtAsc(patientId);
        } else {
            appointments = appointmentRepository.findAll(DEFAULT_SORT);
        }
        return appointments.stream().map(appointmentMapper::toResponse).toList();
    }

    public void checkDoctorAvailability(
            UUID doctorId,
            Instant scheduledAt,
            int durationMinutes
    ) {
        TimeSlot timeSlot = validateTimeSlot(scheduledAt, durationMinutes);
        requireDoctorExists(doctorId);
        boolean conflict = appointmentRepository.hasDoctorConflict(
                doctorId,
                timeSlot.start(),
                timeSlot.end(),
                BLOCKING_STATUSES
        );
        if (conflict) {
            throw new DuplicateResourceException("Doctor is not available for the requested time slot");
        }
    }

    @Transactional
    public AppointmentResponse rescheduleAppointment(UUID id, AppointmentRequest request) {
        TimeSlot timeSlot = validateTimeSlot(request.scheduledAt(), request.durationMinutes());
        Appointment appointment = lockAppointment(id);
        if (!appointment.getStatus().blocksTimeSlot()) {
            throw new IllegalArgumentException("Only scheduled or confirmed appointments can be rescheduled");
        }
        Doctor doctor = lockDoctor(request.doctorId());
        Patient patient = lockPatient(request.patientId());
        assertParticipantsAvailable(request.doctorId(), request.patientId(), timeSlot, id);
        appointmentMapper.updateEntity(appointment, request, doctor, patient);
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Rescheduled appointment ID: {} to start at: {}", saved.getUuid(), saved.getScheduledAt());
        return appointmentMapper.toResponse(saved);
    }

    @Transactional
    public AppointmentResponse updateStatus(UUID id, AppointmentStatus status) {
        Appointment appointment = lockAppointment(id);
        AppointmentStatus previousStatus = appointment.getStatus();
        appointment.transitionTo(status);
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Changed appointment ID: {} status from: {} to: {}", id, previousStatus, status);
        return appointmentMapper.toResponse(saved);
    }

    @Transactional
    public void deleteAppointment(UUID id) {
        Appointment appointment = lockAppointment(id);
        appointmentRepository.delete(appointment);
        log.info("Deleted appointment ID: {}", id);
    }

    private Doctor lockDoctor(UUID id) {
        return doctorRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));
    }

    private Patient lockPatient(UUID id) {
        return patientRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + id));
    }

    private Appointment findAppointment(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
    }

    private Appointment lockAppointment(UUID id) {
        return appointmentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
    }

    private void assertParticipantsAvailable(
            UUID doctorId,
            UUID patientId,
            TimeSlot timeSlot,
            UUID excludedAppointmentId
    ) {
        if (appointmentRepository.hasConflictingAppointment(
                doctorId,
                patientId,
                timeSlot.start(),
                timeSlot.end(),
                BLOCKING_STATUSES,
                excludedAppointmentId
        )) {
            throw new DuplicateResourceException("The doctor or patient already has an appointment during this time slot");
        }
    }

    private TimeSlot validateTimeSlot(Instant scheduledAt, Integer durationMinutes) {
        if (scheduledAt == null || !scheduledAt.isAfter(clock.instant())) {
            throw new IllegalArgumentException("Appointment start time must be in the future");
        }
        if (durationMinutes == null
                || durationMinutes < MIN_DURATION_MINUTES
                || durationMinutes > MAX_DURATION_MINUTES) {
            throw new IllegalArgumentException(
                    "Appointment duration must be between " + MIN_DURATION_MINUTES
                            + " and " + MAX_DURATION_MINUTES + " minutes"
            );
        }
        return new TimeSlot(scheduledAt, scheduledAt.plus(Duration.ofMinutes(durationMinutes)));
    }

    private void requireDoctorExists(UUID doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found with ID: " + doctorId);
        }
    }

    private void requirePatientExists(UUID patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with ID: " + patientId);
        }
    }

    private record TimeSlot(Instant start, Instant end) {
    }
}
