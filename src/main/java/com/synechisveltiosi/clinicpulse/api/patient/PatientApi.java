package com.synechisveltiosi.clinicpulse.api.patient;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public final class PatientApi {

    private PatientApi() {
    }

    public record PatientRequest(
            @NotBlank(message = "Medical record number is required")
            @Size(max = 50, message = "Medical record number must not exceed 50 characters")
            String medicalRecordNumber,

            @NotNull(message = "Date of birth is required")
            @Past(message = "Date of birth must be in the past")
            LocalDate dateOfBirth,

            @NotBlank(message = "Gender is required")
            @Size(max = 30, message = "Gender must not exceed 30 characters")
            String gender,

            @Size(max = 10, message = "Blood group must not exceed 10 characters")
            String bloodGroup,

            @NotBlank(message = "Phone number is required")
            @Size(max = 30, message = "Phone number must not exceed 30 characters")
            String phoneNumber,

            @Email(message = "Invalid email format")
            @Size(max = 254, message = "Email must not exceed 254 characters")
            String email,

            @Size(max = 500, message = "Address must not exceed 500 characters")
            String address,

            @Size(max = 150, message = "Emergency contact must not exceed 150 characters")
            String emergencyContact,

            @Size(max = 4000, message = "Medical history must not exceed 4000 characters")
            String medicalHistory,

            @Size(max = 2000, message = "Allergies must not exceed 2000 characters")
            String allergies
    ) {
    }

    public record PatientResponse(
            UUID uuid,
            UUID userId,
            String firstName,
            String lastName,
            String medicalRecordNumber,
            LocalDate dateOfBirth,
            String gender,
            String bloodGroup,
            String phoneNumber,
            String email,
            String address,
            String emergencyContact,
            String medicalHistory,
            String allergies
    ) {
    }
}
