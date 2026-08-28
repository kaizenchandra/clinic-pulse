package com.synechisveltiosi.clinicpulse.mapper;

import com.synechisveltiosi.clinicpulse.api.doctor.DoctorApi.*;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class DoctorMapper {

    public Doctor toEntity(DoctorRequest request, User user) {
        if (request == null) {
            return null;
        }

        return Doctor.builder()
                .user(user)
                .specialization(request.specialization())
                .licenseNumber(request.licenseNumber())
                .yearsOfExperience(request.yearsOfExperience())
                .bio(request.bio())
                .build();
    }

    public void updateEntity(Doctor doctor, DoctorRequest request) {
        if (doctor == null || request == null) {
            return;
        }
        doctor.setSpecialization(request.specialization());
        doctor.setLicenseNumber(request.licenseNumber());
        doctor.setYearsOfExperience(request.yearsOfExperience());
        doctor.setBio(request.bio());
    }

    public DoctorResponse toResponse(Doctor doctor) {
        if (doctor == null) {
            return null;
        }
        final User user = Objects.requireNonNull(doctor.getUser());

        return new DoctorResponse(
                doctor.getUuid(),
                user != null ? user.getUuid() : null,
                user.getFirstName(),
                user.getLastName(),
                doctor.getSpecialization(),
                doctor.getLicenseNumber(),
                doctor.getYearsOfExperience(),
                doctor.getBio(),
                toResponse(doctor.getContactDetails()),
                toCertificationResponseList(doctor.getCertifications()),
                toEducationResponseList(doctor.getEducations()),
                toInsuranceDetailsResponseList(doctor.getInsuranceDetails())
        );
    }

    public ContactDetails toEntity(ContactDetailsRequest request) {
        if (request == null) {
            return null;
        }

        return ContactDetails.builder()
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .address(request.address())
                .city(request.city())
                .state(request.state())
                .postalCode(request.postalCode())
                .country(request.country())
                .emergencyContact(request.emergencyContact())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .build();
    }

    public ContactDetailsResponse toResponse(ContactDetails contactDetails) {
        if (contactDetails == null) {
            return null;
        }

        return new ContactDetailsResponse(
                contactDetails.getEmail(),
                contactDetails.getPhoneNumber(),
                contactDetails.getAddress(),
                contactDetails.getCity(),
                contactDetails.getState(),
                contactDetails.getPostalCode(),
                contactDetails.getCountry(),
                contactDetails.getEmergencyContact(),
                contactDetails.getLatitude(),
                contactDetails.getLongitude()
        );
    }

    public Certification toEntity(CertificationRequest request) {
        if (request == null) {
            return null;
        }

        return Certification.builder()
                .certificationName(request.certificationName())
                .issuingOrganization(request.issuingOrganization())
                .issueDate(request.issueDate())
                .expirationDate(request.expirationDate())
                .certificateNumber(request.certificateNumber())
                .build();
    }

    public CertificationResponse toResponse(Certification certification) {
        if (certification == null) {
            return null;
        }

        return new CertificationResponse(
                certification.getUuid(),
                certification.getCertificationName(),
                certification.getIssuingOrganization(),
                certification.getIssueDate(),
                certification.getExpirationDate(),
                certification.getCertificateNumber()
        );
    }

    public List<CertificationResponse> toCertificationResponseList(List<Certification> certifications) {
        if (certifications == null) {
            return Collections.emptyList();
        }
        return certifications.stream().map(this::toResponse).toList();
    }

    public Education toEntity(EducationRequest request) {
        if (request == null) {
            return null;
        }

        return Education.builder()
                .degree(request.degree())
                .institution(request.institution())
                .fieldOfStudy(request.fieldOfStudy())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .graduationYear(request.graduationYear())
                .build();
    }

    public EducationResponse toResponse(Education education) {
        if (education == null) {
            return null;
        }

        return new EducationResponse(
                education.getUuid(),
                education.getDegree(),
                education.getInstitution(),
                education.getFieldOfStudy(),
                education.getStartDate(),
                education.getEndDate(),
                education.getGraduationYear()
        );
    }

    public List<EducationResponse> toEducationResponseList(List<Education> educations) {
        if (educations == null) {
            return Collections.emptyList();
        }
        return educations.stream().map(this::toResponse).toList();
    }

    public InsuranceDetails toEntity(InsuranceDetailsRequest request) {
        if (request == null) {
            return null;
        }

        return InsuranceDetails.builder()
                .providerName(request.providerName())
                .policyNumber(request.policyNumber())
                .groupNumber(request.groupNumber())
                .planType(request.planType())
                .expirationDate(request.expirationDate())
                .build();
    }

    public InsuranceDetailsResponse toResponse(InsuranceDetails insuranceDetails) {
        if (insuranceDetails == null) {
            return null;
        }

        return new InsuranceDetailsResponse(
                insuranceDetails.getUuid(),
                insuranceDetails.getProviderName(),
                insuranceDetails.getPolicyNumber(),
                insuranceDetails.getGroupNumber(),
                insuranceDetails.getPlanType(),
                insuranceDetails.getExpirationDate()
        );
    }

    public List<InsuranceDetailsResponse> toInsuranceDetailsResponseList(List<InsuranceDetails> insuranceDetailsList) {
        if (insuranceDetailsList == null) {
            return Collections.emptyList();
        }
        return insuranceDetailsList.stream().map(this::toResponse).toList();
    }
}
