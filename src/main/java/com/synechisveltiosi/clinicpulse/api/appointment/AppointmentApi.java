package com.synechisveltiosi.clinicpulse.api.appointment;

import com.synechisveltiosi.clinicpulse.model.enums.AppointmentStatus;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.UUID;

public final class AppointmentApi {

    private AppointmentApi() {
    }

    /**
     * The name is intentionally retained as requested for API compatibility.
     */
    public record AppointmentRequest(
            @NotNull(message = "Doctor ID is required")
            UUID doctorId,

            @NotNull(message = "Patient ID is required")
            UUID patientId,

            @NotNull(message = "Appointment start time is required")
            @Future(message = "Appointment start time must be in the future")
            Instant scheduledAt,

            @NotNull(message = "Appointment duration is required")
            @Min(value = 5, message = "Appointment duration must be at least 5 minutes")
            @Max(value = 480, message = "Appointment duration must not exceed 480 minutes")
            Integer durationMinutes,

            @NotBlank(message = "Appointment reason is required")
            @Size(max = 1000, message = "Appointment reason must not exceed 1000 characters")
            String reason,

            @Size(max = 2000, message = "Appointment notes must not exceed 2000 characters")
            String notes
    ) {
    }

    public record AppointmentStatusRequest(
            @NotNull(message = "Appointment status is required")
            AppointmentStatus status
    ) {
    }

    public record DoctorAvailabilityResponse(
            UUID doctorId,
            Instant requestedStart,
            Instant requestedEnd,
            Integer durationMinutes,
            boolean available
    ) {
    }

    public record AppointmentResponse(
            UUID uuid,
            UUID doctorId,
            String doctorName,
            UUID patientId,
            String patientName,
            Instant scheduledAt,
            Instant scheduledEndAt,
            Integer durationMinutes,
            String reason,
            String notes,
            AppointmentStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}
