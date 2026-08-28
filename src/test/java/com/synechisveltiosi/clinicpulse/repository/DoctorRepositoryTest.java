package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.doctor.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class DoctorRepositoryTest {

    @Autowired
    private DoctorRepository doctorRepository;

    @Test
    @DisplayName("Save doctor with nested relationships and query by ID")
    void saveAndFindDoctorById_successful() {
        ContactDetails contact = ContactDetails.builder()
                .email("dr.brown@example.com")
                .phoneNumber("+1-555-1122")
                .address("100 Main St")
                .city("Boston")
                .state("MA")
                .postalCode("02108")
                .country("USA")
                .emergencyContact("+1-555-9988")
                .build();

        Doctor doctor = Doctor.builder()
                .firstName("Sarah")
                .lastName("Brown")
                .specialization("Neurology")
                .licenseNumber("NEURO-8899")
                .yearsOfExperience(8)
                .bio("Specialist in neurology")
                .contactDetails(contact)
                .build();

        Certification cert = Certification.builder()
                .certificationName("Neurology Specialist")
                .issuingOrganization("ABPN")
                .issueDate(LocalDate.of(2021, 5, 10))
                .certificateNumber("ABPN-555")
                .build();
        doctor.addCertification(cert);

        Education edu = Education.builder()
                .degree("MD")
                .institution("Johns Hopkins")
                .fieldOfStudy("Neurology")
                .startDate(LocalDate.of(2013, 9, 1))
                .endDate(LocalDate.of(2017, 5, 20))
                .graduationYear(2017)
                .build();
        doctor.addEducation(edu);

        InsuranceDetails insurance = InsuranceDetails.builder()
                .providerName("Aetna")
                .policyNumber("AET-123456")
                .groupNumber("GRP-777")
                .planType("HMO")
                .expirationDate(LocalDate.of(2028, 12, 31))
                .build();
        doctor.addInsuranceDetails(insurance);

        Doctor savedDoctor = doctorRepository.saveAndFlush(doctor);

        assertNotNull(savedDoctor.getUuid());
        assertEquals("Sarah", savedDoctor.getFirstName());
        assertEquals(1, savedDoctor.getCertifications().size());
        assertEquals(1, savedDoctor.getEducations().size());
        assertEquals(1, savedDoctor.getInsuranceDetails().size());

        Optional<Doctor> foundOpt = doctorRepository.findById(savedDoctor.getUuid());
        assertTrue(foundOpt.isPresent());
        Doctor found = foundOpt.get();
        assertEquals("NEURO-8899", found.getLicenseNumber());
        assertEquals("dr.brown@example.com", found.getContactDetails().getEmail());
    }

    @Test
    @DisplayName("Check license existence and find by specialization")
    void checkLicenseAndSpecializationQuery_successful() {
        Doctor doc1 = Doctor.builder()
                .firstName("Alice")
                .lastName("Walker")
                .specialization("Pediatrics")
                .licenseNumber("PED-1111")
                .yearsOfExperience(5)
                .build();

        Doctor doc2 = Doctor.builder()
                .firstName("Bob")
                .lastName("Miller")
                .specialization("pediatrics")
                .licenseNumber("PED-2222")
                .yearsOfExperience(12)
                .build();

        doctorRepository.saveAllAndFlush(List.of(doc1, doc2));

        assertTrue(doctorRepository.existsByLicenseNumber("PED-1111"));
        assertFalse(doctorRepository.existsByLicenseNumber("NON-EXISTENT"));

        List<Doctor> pediatricians = doctorRepository.findBySpecializationIgnoreCase("PEDIATRICS");
        assertEquals(2, pediatricians.size());

        assertTrue(doctorRepository.existsByLicenseNumberAndUuidNot("PED-2222", doc1.getUuid()));
        assertFalse(doctorRepository.existsByLicenseNumberAndUuidNot("PED-1111", doc1.getUuid()));
    }
}
