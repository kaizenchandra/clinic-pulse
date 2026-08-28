package com.synechisveltiosi.clinicpulse.model.entity.appointment;

import com.synechisveltiosi.clinicpulse.model.entity.doctor.Doctor;
import com.synechisveltiosi.clinicpulse.model.entity.patient.Patient;
import com.synechisveltiosi.clinicpulse.model.enums.AppointmentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "appointments",
        indexes = {
                @Index(name = "idx_appointment_doctor_time", columnList = "doctor_uuid, scheduled_at"),
                @Index(name = "idx_appointment_patient_time", columnList = "patient_uuid, scheduled_at"),
                @Index(name = "idx_appointment_status_time", columnList = "status, scheduled_at")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Appointment implements Serializable {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_uuid", nullable = false)
    @ToString.Exclude
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_uuid", nullable = false)
    @ToString.Exclude
    private Patient patient;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Column(name = "scheduled_end_at", nullable = false)
    private Instant scheduledEndAt;

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Column(length = 2000)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    public void transitionTo(AppointmentStatus targetStatus) {
        if (targetStatus == null) {
            throw new IllegalArgumentException("Appointment status is required");
        }
        if (!status.canTransitionTo(targetStatus)) {
            throw new IllegalArgumentException(
                    "Invalid appointment status transition from " + status + " to " + targetStatus
            );
        }
        status = targetStatus;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = createdAt == null ? now : createdAt;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
