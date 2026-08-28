package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.patient.PatientApi.PatientRequest;
import com.synechisveltiosi.clinicpulse.api.patient.PatientApi.PatientResponse;
import com.synechisveltiosi.clinicpulse.exception.DuplicateResourceException;
import com.synechisveltiosi.clinicpulse.exception.ResourceNotFoundException;
import com.synechisveltiosi.clinicpulse.mapper.PatientMapper;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.entity.patient.Patient;
import com.synechisveltiosi.clinicpulse.model.enums.Role;
import com.synechisveltiosi.clinicpulse.repository.PatientRepository;
import com.synechisveltiosi.clinicpulse.repository.UserRepository;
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
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PatientMapper patientMapper;

    @Transactional
    public PatientResponse registerPatient(UUID userId, PatientRequest request) {
        log.info("Registering patient for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (patientRepository.existsByUser_Uuid(userId)) {
            throw new DuplicateResourceException("Patient already registered for user with ID: " + userId);
        }
        assertMedicalRecordNumberAvailable(request.medicalRecordNumber(), null);

        Patient patient = patientMapper.toEntity(request, user);
        if (user.getRole() != Role.PATIENT && user.getRole() != Role.ADMIN) {
            user.setRole(Role.PATIENT);
            userRepository.save(user);
        }

        Patient saved = patientRepository.save(patient);
        log.info("Registered patient ID: {} for user ID: {}", saved.getUuid(), userId);
        return patientMapper.toResponse(saved);
    }

    public PatientResponse getPatientById(UUID id) {
        return patientMapper.toResponse(findPatient(id));
    }

    public PatientResponse getPatientByUserId(UUID userId) {
        Patient patient = patientRepository.findByUser_Uuid(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found for user ID: " + userId));
        return patientMapper.toResponse(patient);
    }

    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll().stream().map(patientMapper::toResponse).toList();
    }

    @Transactional
    public PatientResponse updatePatient(UUID id, PatientRequest request) {
        Patient patient = findPatient(id);
        assertMedicalRecordNumberAvailable(request.medicalRecordNumber(), id);
        patientMapper.updateEntity(patient, request);
        return patientMapper.toResponse(patientRepository.save(patient));
    }

    @Transactional
    public void deletePatient(UUID id) {
        Patient patient = findPatient(id);
        patientRepository.delete(patient);
        log.info("Deleted patient ID: {}", id);
    }

    private Patient findPatient(UUID id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + id));
    }

    private void assertMedicalRecordNumberAvailable(String medicalRecordNumber, UUID excludedId) {
        String normalizedNumber = medicalRecordNumber.trim();
        boolean exists = excludedId == null
                ? patientRepository.existsByMedicalRecordNumberIgnoreCase(normalizedNumber)
                : patientRepository.existsByMedicalRecordNumberIgnoreCaseAndUuidNot(normalizedNumber, excludedId);
        if (exists) {
            throw new DuplicateResourceException(
                    "Patient with medical record number '" + normalizedNumber + "' already exists"
            );
        }
    }
}
