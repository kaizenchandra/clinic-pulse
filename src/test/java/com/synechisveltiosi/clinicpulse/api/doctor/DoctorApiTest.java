package com.synechisveltiosi.clinicpulse.api.doctor;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DoctorApiTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    @DisplayName("Valid doctor request components pass validation")
    void validDoctorRequestComponents_passValidation() {
        DoctorApi.ContactDetailsRequest contactDetails = new DoctorApi.ContactDetailsRequest(
                "doctor.smith@example.com",
                "+1-555-0199",
                "123 Medical Center Blvd",
                "New York",
                "NY",
                "10001",
                "USA",
                "+1-555-0100"
        );

        DoctorApi.CertificationRequest certification = new DoctorApi.CertificationRequest(
                "Board Certified Cardiologist",
                "American Board of Internal Medicine",
                LocalDate.of(2020, 6, 15),
                LocalDate.of(2030, 6, 15),
                "ABIM-123456"
        );

        DoctorApi.EducationRequest education = new DoctorApi.EducationRequest(
                "Doctor of Medicine (MD)",
                "Harvard Medical School",
                "Cardiology",
                LocalDate.of(2012, 9, 1),
                LocalDate.of(2016, 5, 30),
                2016
        );

        DoctorApi.InsuranceDetailsRequest insurance = new DoctorApi.InsuranceDetailsRequest(
                "Blue Cross Blue Shield",
                "POL-987654321",
                "GRP-112233",
                "Preferred Provider Organization (PPO)",
                LocalDate.of(2027, 12, 31)
        );

        DoctorApi.DoctorRequest doctor = new DoctorApi.DoctorRequest(
                "Cardiology",
                "MD-LIC-789012",
                10,
                "Experienced cardiologist specializing in cardiovascular health."
        );

        Set<ConstraintViolation<DoctorApi.DoctorRequest>> violations = validator.validate(doctor);
        assertTrue(violations.isEmpty(), "Expected no violations for valid doctor request");
        assertTrue(validator.validate(contactDetails).isEmpty());
        assertTrue(validator.validate(certification).isEmpty());
        assertTrue(validator.validate(education).isEmpty());
        assertTrue(validator.validate(insurance).isEmpty());
    }

    @Test
    @DisplayName("Invalid doctor request components fail validation")
    void invalidDoctorRequestComponents_failValidation() {
        DoctorApi.ContactDetailsRequest invalidContact = new DoctorApi.ContactDetailsRequest(
                "invalid-email-format",
                "",
                "123 Main St",
                "City",
                "State",
                "12345",
                "Country",
                "Emergency"
        );

        DoctorApi.DoctorRequest invalidDoctor = new DoctorApi.DoctorRequest(
                "",
                "",
                -1,
                null
        );

        Set<ConstraintViolation<DoctorApi.DoctorRequest>> violations = validator.validate(invalidDoctor);
        assertFalse(violations.isEmpty(), "Expected validation violations");

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("specialization")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("licenseNumber")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("yearsOfExperience")));
        Set<ConstraintViolation<DoctorApi.ContactDetailsRequest>> contactViolations = validator.validate(invalidContact);
        assertTrue(contactViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
        assertTrue(contactViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("phoneNumber")));
    }

    @Test
    @DisplayName("Invalid nested Certification, Education, and Insurance fail validation")
    void invalidNestedModels_failValidation() {
        DoctorApi.CertificationRequest invalidCert = new DoctorApi.CertificationRequest(
                "",
                "",
                null,
                null,
                null
        );

        DoctorApi.EducationRequest invalidEdu = new DoctorApi.EducationRequest(
                "",
                "",
                null,
                null,
                null,
                null
        );

        DoctorApi.InsuranceDetailsRequest invalidInsurance = new DoctorApi.InsuranceDetailsRequest(
                "",
                "",
                null,
                null,
                null
        );

        Set<ConstraintViolation<DoctorApi.CertificationRequest>> certViolations = validator.validate(invalidCert);
        assertFalse(certViolations.isEmpty());
        assertTrue(certViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("certificationName")));
        assertTrue(certViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("issuingOrganization")));
        assertTrue(certViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("issueDate")));

        Set<ConstraintViolation<DoctorApi.EducationRequest>> eduViolations = validator.validate(invalidEdu);
        assertFalse(eduViolations.isEmpty());
        assertTrue(eduViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("degree")));
        assertTrue(eduViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("institution")));

        Set<ConstraintViolation<DoctorApi.InsuranceDetailsRequest>> insViolations = validator.validate(invalidInsurance);
        assertFalse(insViolations.isEmpty());
        assertTrue(insViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("providerName")));
        assertTrue(insViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("policyNumber")));
    }

    @Test
    @DisplayName("Valid DoctorRegistrationRequest passes validation")
    void validDoctorRegistrationRequest_passesValidation() {
        DoctorApi.DoctorRequest registrationRequest = new DoctorApi.DoctorRequest(
                "Neurology",
                "NEU-9988",
                5,
                "Neurology specialist"
        );

        Set<ConstraintViolation<DoctorApi.DoctorRequest>> violations = validator.validate(registrationRequest);
        assertTrue(violations.isEmpty());
        assertEquals("Neurology", registrationRequest.specialization());
        assertEquals("NEU-9988", registrationRequest.licenseNumber());
        assertEquals(5, registrationRequest.yearsOfExperience());
    }

    @Test
    @DisplayName("Invalid DoctorRegistrationRequest fails validation")
    void invalidDoctorRegistrationRequest_failsValidation() {
        DoctorApi.DoctorRequest invalid = new DoctorApi.DoctorRequest(
                "",
                "",
                -2,
                null
        );

        Set<ConstraintViolation<DoctorApi.DoctorRequest>> violations = validator.validate(invalid);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("specialization")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("licenseNumber")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("yearsOfExperience")));
    }
}
