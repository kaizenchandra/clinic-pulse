package com.synechisveltiosi.clinicpulse.api.doctor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class DoctorApi {

    private DoctorApi() {
    }


    public record DoctorRequest(
            @NotBlank(message = "Specialization is required")
            String specialization,

            @NotBlank(message = "License number is required")
            String licenseNumber,

            @PositiveOrZero(message = "Years of experience must be non-negative")
            Integer yearsOfExperience,

            String bio
    ) {
    }

    public record CertificationRequest(
            @NotBlank(message = "Certification name is required")
            String certificationName,

            @NotBlank(message = "Issuing organization is required")
            String issuingOrganization,

            @NotNull(message = "Issue date is required")
            LocalDate issueDate,

            LocalDate expirationDate,

            String certificateNumber
    ) {
    }

    public record EducationRequest(
            @NotBlank(message = "Degree is required")
            String degree,

            @NotBlank(message = "Institution is required")
            String institution,

            String fieldOfStudy,

            LocalDate startDate,

            LocalDate endDate,

            Integer graduationYear
    ) {
    }

    public record InsuranceDetailsRequest(
            @NotBlank(message = "Insurance provider name is required")
            String providerName,

            @NotBlank(message = "Policy number is required")
            String policyNumber,

            String groupNumber,

            String planType,

            LocalDate expirationDate
    ) {
    }

    public record ContactDetailsRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Invalid email format")
            String email,

            @NotBlank(message = "Phone number is required")
            String phoneNumber,

            String address,

            String city,

            String state,

            String postalCode,

            String country,

            String emergencyContact,

            @jakarta.validation.constraints.DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
            @jakarta.validation.constraints.DecimalMax(value = "90.0", message = "Latitude must be at most 90")
            BigDecimal latitude,

            @jakarta.validation.constraints.DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
            @jakarta.validation.constraints.DecimalMax(value = "180.0", message = "Longitude must be at most 180")
            BigDecimal longitude
    ) {
        public ContactDetailsRequest(String email, String phoneNumber, String address, String city,
                                     String state, String postalCode, String country, String emergencyContact) {
            this(email, phoneNumber, address, city, state, postalCode, country, emergencyContact, null, null);
        }
    }

    public record DoctorResponse(
            UUID uuid,
            UUID userId,
            String firstName,
            String lastName,
            String specialization,
            String licenseNumber,
            Integer yearsOfExperience,
            String bio,
            ContactDetailsResponse contactDetails,
            List<CertificationResponse> certifications,
            List<EducationResponse> educations,
            List<InsuranceDetailsResponse> insuranceDetails
    ) {
        public DoctorResponse(
                UUID uuid,
                String firstName,
                String lastName,
                String specialization,
                String licenseNumber,
                Integer yearsOfExperience,
                String bio,
                ContactDetailsResponse contactDetails,
                List<CertificationResponse> certifications,
                List<EducationResponse> educations,
                List<InsuranceDetailsResponse> insuranceDetails
        ) {
            this(uuid, null, firstName, lastName, specialization, licenseNumber, yearsOfExperience, bio, contactDetails, certifications, educations, insuranceDetails);
        }
    }

    public record ContactDetailsResponse(
            String email,
            String phoneNumber,
            String address,
            String city,
            String state,
            String postalCode,
            String country,
            String emergencyContact,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        public ContactDetailsResponse(String email, String phoneNumber, String address, String city,
                                      String state, String postalCode, String country, String emergencyContact) {
            this(email, phoneNumber, address, city, state, postalCode, country, emergencyContact, null, null);
        }
    }

    public record CertificationResponse(
            UUID uuid,
            String certificationName,
            String issuingOrganization,
            LocalDate issueDate,
            LocalDate expirationDate,
            String certificateNumber
    ) {
    }

    public record EducationResponse(
            UUID uuid,
            String degree,
            String institution,
            String fieldOfStudy,
            LocalDate startDate,
            LocalDate endDate,
            Integer graduationYear
    ) {
    }

    public record InsuranceDetailsResponse(
            UUID uuid,
            String providerName,
            String policyNumber,
            String groupNumber,
            String planType,
            LocalDate expirationDate
    ) {
    }
}
