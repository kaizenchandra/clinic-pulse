package com.synechisveltiosi.clinicpulse.mapper;

import com.synechisveltiosi.clinicpulse.api.patient.PatientApi.PatientRequest;
import com.synechisveltiosi.clinicpulse.api.patient.PatientApi.PatientResponse;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.entity.patient.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public Patient toEntity(PatientRequest request, User user) {
        return Patient.builder()
                .user(user)
                .medicalRecordNumber(request.medicalRecordNumber().trim())
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender().trim())
                .bloodGroup(trimToNull(request.bloodGroup()))
                .phoneNumber(request.phoneNumber().trim())
                .email(trimToNull(request.email()))
                .address(trimToNull(request.address()))
                .emergencyContact(trimToNull(request.emergencyContact()))
                .medicalHistory(trimToNull(request.medicalHistory()))
                .allergies(trimToNull(request.allergies()))
                .build();
    }

    public void updateEntity(Patient patient, PatientRequest request) {
        patient.setMedicalRecordNumber(request.medicalRecordNumber().trim());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender().trim());
        patient.setBloodGroup(trimToNull(request.bloodGroup()));
        patient.setPhoneNumber(request.phoneNumber().trim());
        patient.setEmail(trimToNull(request.email()));
        patient.setAddress(trimToNull(request.address()));
        patient.setEmergencyContact(trimToNull(request.emergencyContact()));
        patient.setMedicalHistory(trimToNull(request.medicalHistory()));
        patient.setAllergies(trimToNull(request.allergies()));
    }

    public PatientResponse toResponse(Patient patient) {
        User user = patient.getUser();
        return new PatientResponse(
                patient.getUuid(),
                user.getUuid(),
                user.getFirstName(),
                user.getLastName(),
                patient.getMedicalRecordNumber(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getBloodGroup(),
                patient.getPhoneNumber(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getEmergencyContact(),
                patient.getMedicalHistory(),
                patient.getAllergies()
        );
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
