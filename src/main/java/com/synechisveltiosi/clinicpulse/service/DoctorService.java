package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.doctor.DoctorApi.*;
import com.synechisveltiosi.clinicpulse.exception.DuplicateResourceException;
import com.synechisveltiosi.clinicpulse.exception.ResourceNotFoundException;
import com.synechisveltiosi.clinicpulse.mapper.DoctorMapper;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.*;
import com.synechisveltiosi.clinicpulse.model.enums.Role;
import com.synechisveltiosi.clinicpulse.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final CertificationRepository certificationRepository;
    private final EducationRepository educationRepository;
    private final InsuranceDetailsRepository insuranceDetailsRepository;
    private final DoctorMapper doctorMapper;

    @Transactional
    public DoctorResponse registerDoctor(UUID userId, DoctorRequest request) {
        log.info("Registering doctor for user ID: {} with license number: {}", userId, request.licenseNumber());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (doctorRepository.existsByUser_Uuid(userId)) {
            throw new DuplicateResourceException("Doctor already registered for user with ID: " + userId);
        }

        if (doctorRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new DuplicateResourceException("Doctor with license number '" + request.licenseNumber() + "' already exists");
        }

        Doctor doctor = doctorMapper.toEntity(request, user);
        doctor.setUser(user);

        if (user.getRole() != Role.DOCTOR && user.getRole() != Role.ADMIN) {
            user.setRole(Role.DOCTOR);
            userRepository.save(user);
        }

        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Successfully registered doctor with ID: {} for user ID: {}", savedDoctor.getUuid(), userId);

        return doctorMapper.toResponse(savedDoctor);
    }


    public DoctorResponse getDoctorById(UUID uuid) {
        log.info("Fetching doctor with ID: {}", uuid);
        Doctor doctor = findDoctorEntity(uuid);
        return doctorMapper.toResponse(doctor);
    }

    public DoctorResponse getDoctorByUserId(UUID userId) {
        log.info("Fetching doctor for user ID: {}", userId);
        Doctor doctor = doctorRepository.findByUser_Uuid(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found for user ID: " + userId));
        return doctorMapper.toResponse(doctor);
    }

    public List<DoctorResponse> getAllDoctors(String specialization) {
        log.info("Fetching all doctors with specialization filter: {}", specialization);
        List<Doctor> doctors;
        if (specialization != null && !specialization.isBlank()) {
            doctors = doctorRepository.findBySpecializationIgnoreCase(specialization.trim());
        } else {
            doctors = doctorRepository.findAll();
        }
        return doctors.stream().map(doctorMapper::toResponse).toList();
    }

    @Transactional
    public DoctorResponse updateDoctor(UUID uuid, DoctorRequest request) {
        log.info("Updating doctor with ID: {}", uuid);
        Doctor existingDoctor = doctorRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + uuid));

        if (doctorRepository.existsByLicenseNumberAndUuidNot(request.licenseNumber(), uuid)) {
            throw new DuplicateResourceException("Doctor with license number '" + request.licenseNumber() + "' already exists");
        }

        doctorMapper.updateEntity(existingDoctor, request);
        Doctor updatedDoctor = doctorRepository.save(existingDoctor);
        log.info("Successfully updated doctor with ID: {}", updatedDoctor.getUuid());

        return doctorMapper.toResponse(updatedDoctor);
    }

    @Transactional
    public void deleteDoctor(UUID uuid) {
        log.info("Deleting doctor with ID: {}", uuid);
        if (!doctorRepository.existsById(uuid)) {
            throw new ResourceNotFoundException("Doctor not found with ID: " + uuid);
        }
        doctorRepository.deleteById(uuid);
        log.info("Successfully deleted doctor with ID: {}", uuid);
    }

    @Transactional
    public ContactDetailsResponse saveContactDetails(UUID doctorId, ContactDetailsRequest request) {
        log.info("Saving contact details for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        ContactDetails contactDetails = doctorMapper.toEntity(request);
        doctor.setContactDetails(contactDetails);
        doctorRepository.save(doctor);
        return doctorMapper.toResponse(contactDetails);
    }

    public ContactDetailsResponse getContactDetails(UUID doctorId) {
        log.info("Fetching contact details for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        if (doctor.getContactDetails() == null) {
            throw new ResourceNotFoundException("Contact details not found for doctor with ID: " + doctorId);
        }
        return doctorMapper.toResponse(doctor.getContactDetails());
    }

    @Transactional
    public CertificationResponse addCertification(UUID doctorId, CertificationRequest request) {
        log.info("Adding certification for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        Certification certification = doctorMapper.toEntity(request);
        certification.setDoctor(doctor);
        Certification saved = certificationRepository.saveAndFlush(certification);
        doctor.getCertifications().add(saved);
        return doctorMapper.toResponse(saved);
    }

    public List<CertificationResponse> getCertifications(UUID doctorId) {
        log.info("Fetching certifications for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        return doctorMapper.toCertificationResponseList(doctor.getCertifications());
    }

    @Transactional
    public void deleteCertification(UUID doctorId, UUID certificationId) {
        log.info("Deleting certification with ID: {} for doctor ID: {}", certificationId, doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        Certification certification = doctor.getCertifications().stream()
                .filter(c -> certificationId.equals(c.getUuid()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Certification not found with ID: " + certificationId));
        doctor.removeCertification(certification);
        certificationRepository.delete(certification);
        doctorRepository.save(doctor);
    }

    @Transactional
    public EducationResponse addEducation(UUID doctorId, EducationRequest request) {
        log.info("Adding education for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        Education education = doctorMapper.toEntity(request);
        education.setDoctor(doctor);
        Education saved = educationRepository.saveAndFlush(education);
        doctor.getEducations().add(saved);
        return doctorMapper.toResponse(saved);
    }

    public List<EducationResponse> getEducations(UUID doctorId) {
        log.info("Fetching educations for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        return doctorMapper.toEducationResponseList(doctor.getEducations());
    }

    @Transactional
    public void deleteEducation(UUID doctorId, UUID educationId) {
        log.info("Deleting education with ID: {} for doctor ID: {}", educationId, doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        Education education = doctor.getEducations().stream()
                .filter(e -> educationId.equals(e.getUuid()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Education not found with ID: " + educationId));
        doctor.removeEducation(education);
        educationRepository.delete(education);
        doctorRepository.save(doctor);
    }

    @Transactional
    public InsuranceDetailsResponse addInsuranceDetails(UUID doctorId, InsuranceDetailsRequest request) {
        log.info("Adding insurance details for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        InsuranceDetails insuranceDetails = doctorMapper.toEntity(request);
        insuranceDetails.setDoctor(doctor);
        InsuranceDetails saved = insuranceDetailsRepository.saveAndFlush(insuranceDetails);
        doctor.getInsuranceDetails().add(saved);
        return doctorMapper.toResponse(saved);
    }

    public List<InsuranceDetailsResponse> getInsuranceDetails(UUID doctorId) {
        log.info("Fetching insurance details for doctor ID: {}", doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        return doctorMapper.toInsuranceDetailsResponseList(doctor.getInsuranceDetails());
    }

    @Transactional
    public void deleteInsuranceDetails(UUID doctorId, UUID insuranceId) {
        log.info("Deleting insurance details with ID: {} for doctor ID: {}", insuranceId, doctorId);
        Doctor doctor = findDoctorEntity(doctorId);
        InsuranceDetails insuranceDetails = doctor.getInsuranceDetails().stream()
                .filter(i -> insuranceId.equals(i.getUuid()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Insurance details not found with ID: " + insuranceId));
        doctor.removeInsuranceDetails(insuranceDetails);
        insuranceDetailsRepository.delete(insuranceDetails);
        doctorRepository.save(doctor);
    }

    public Doctor findDoctorEntity(UUID id) {
        return doctorRepository.findById(id)
                .or(() -> doctorRepository.findByUser_Uuid(id))
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));
    }
}
