package com.synechisveltiosi.clinicpulse.mapper;

import com.synechisveltiosi.clinicpulse.api.appointment.AppointmentApi.AppointmentRequest;
import com.synechisveltiosi.clinicpulse.api.appointment.AppointmentApi.AppointmentResponse;
import com.synechisveltiosi.clinicpulse.model.entity.appointment.Appointment;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.Doctor;
import com.synechisveltiosi.clinicpulse.model.entity.patient.Patient;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public Appointment toEntity(AppointmentRequest request, Doctor doctor, Patient patient) {
        Appointment appointment = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .reason(request.reason().trim())
                .notes(trimToNull(request.notes()))
                .build();
        applySchedule(appointment, request);
        return appointment;
    }

    public void updateEntity(Appointment appointment, AppointmentRequest request, Doctor doctor, Patient patient) {
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setReason(request.reason().trim());
        appointment.setNotes(trimToNull(request.notes()));
        applySchedule(appointment, request);
    }

    public AppointmentResponse toResponse(Appointment appointment) {
        var doctorUser = appointment.getDoctor().getUser();
        var patientUser = appointment.getPatient().getUser();
        return new AppointmentResponse(
                appointment.getUuid(),
                appointment.getDoctor().getUuid(),
                fullName(doctorUser.getFirstName(), doctorUser.getLastName()),
                appointment.getPatient().getUuid(),
                fullName(patientUser.getFirstName(), patientUser.getLastName()),
                appointment.getScheduledAt(),
                appointment.getScheduledEndAt(),
                appointment.getDurationMinutes(),
                appointment.getReason(),
                appointment.getNotes(),
                appointment.getStatus(),
                appointment.getCreatedAt(),
                appointment.getUpdatedAt()
        );
    }

    private void applySchedule(Appointment appointment, AppointmentRequest request) {
        appointment.setScheduledAt(request.scheduledAt());
        appointment.setDurationMinutes(request.durationMinutes());
        appointment.setScheduledEndAt(request.scheduledAt().plusSeconds(request.durationMinutes() * 60L));
    }

    private String fullName(String firstName, String lastName) {
        return (firstName + " " + lastName).trim();
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
