package com.synechisveltiosi.clinicpulse.controller;

import com.synechisveltiosi.clinicpulse.api.doctor.DoctorApi;
import com.synechisveltiosi.clinicpulse.api.doctor.DoctorApi.*;
import com.synechisveltiosi.clinicpulse.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;


    @PostMapping({"/{userId}/register"})
    public ResponseEntity<DoctorResponse> registerDoctor(
            @PathVariable("userId") String userId,
            @Valid @RequestBody DoctorApi.DoctorRequest request
    ) {
        log.info("REST request to register Doctor for user ID: {}", userId);
        DoctorResponse response = doctorService.registerDoctor(UUID.fromString(userId), request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/doctors/{id}")
                .buildAndExpand(response.uuid())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<DoctorResponse> getDoctorByUserId(@PathVariable("userId") UUID userId) {
        log.info("REST request to get Doctor by User ID: {}", userId);
        return ResponseEntity.ok(doctorService.getDoctorByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getDoctorById(@PathVariable("id") UUID id) {
        log.info("REST request to get Doctor by ID: {}", id);
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    @GetMapping
    public ResponseEntity<List<DoctorResponse>> getAllDoctors(
            @RequestParam(value = "specialization", required = false) String specialization
    ) {
        log.info("REST request to get all Doctors, specialization: {}", specialization);
        return ResponseEntity.ok(doctorService.getAllDoctors(specialization));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable("id") UUID id,
            @Valid @RequestBody DoctorRequest request
    ) {
        log.info("REST request to update Doctor with ID: {}", id);
        return ResponseEntity.ok(doctorService.updateDoctor(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable("id") UUID id) {
        log.info("REST request to delete Doctor with ID: {}", id);
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(
            value = {"/{id}/contact"},
            method = {RequestMethod.POST, RequestMethod.PUT}
    )
    public ResponseEntity<ContactDetailsResponse> saveContactDetails(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ContactDetailsRequest request
    ) {
        log.info("REST request to save contact details for Doctor ID: {}", id);
        ContactDetailsResponse response = doctorService.saveContactDetails(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping({"/{id}/contact"})
    public ResponseEntity<ContactDetailsResponse> getContactDetails(@PathVariable("id") UUID id) {
        log.info("REST request to get contact details for Doctor ID: {}", id);
        return ResponseEntity.ok(doctorService.getContactDetails(id));
    }

    @PostMapping({"/{id}/certifications"})
    public ResponseEntity<CertificationResponse> addCertification(
            @PathVariable("id") UUID id,
            @Valid @RequestBody CertificationRequest request
    ) {
        log.info("REST request to add certification for Doctor ID: {}", id);
        CertificationResponse response = doctorService.addCertification(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/doctors/{id}/certifications/{certId}")
                .buildAndExpand(id, response.uuid())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping({"/{id}/certifications"})
    public ResponseEntity<List<CertificationResponse>> getCertifications(@PathVariable("id") UUID id) {
        log.info("REST request to get certifications for Doctor ID: {}", id);
        return ResponseEntity.ok(doctorService.getCertifications(id));
    }

    @DeleteMapping({"/{id}/certifications/{certificationId}"})
    public ResponseEntity<Void> deleteCertification(
            @PathVariable("id") UUID id,
            @PathVariable("certificationId") UUID certificationId
    ) {
        log.info("REST request to delete certification ID: {} for Doctor ID: {}", certificationId, id);
        doctorService.deleteCertification(id, certificationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping({"/{id}/educations"})
    public ResponseEntity<EducationResponse> addEducation(
            @PathVariable("id") UUID id,
            @Valid @RequestBody EducationRequest request
    ) {
        log.info("REST request to add education for Doctor ID: {}", id);
        EducationResponse response = doctorService.addEducation(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/doctors/{id}/educations/{eduId}")
                .buildAndExpand(id, response.uuid())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping({"/{id}/educations"})
    public ResponseEntity<List<EducationResponse>> getEducations(@PathVariable("id") UUID id) {
        log.info("REST request to get educations for Doctor ID: {}", id);
        return ResponseEntity.ok(doctorService.getEducations(id));
    }

    @DeleteMapping({"/{id}/educations/{educationId}"})
    public ResponseEntity<Void> deleteEducation(
            @PathVariable("id") UUID id,
            @PathVariable("educationId") UUID educationId
    ) {
        log.info("REST request to delete education ID: {} for Doctor ID: {}", educationId, id);
        doctorService.deleteEducation(id, educationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping({"/{id}/insurance-details"})
    public ResponseEntity<InsuranceDetailsResponse> addInsuranceDetails(
            @PathVariable("id") UUID id,
            @Valid @RequestBody InsuranceDetailsRequest request
    ) {
        log.info("REST request to add insurance details for Doctor ID: {}", id);
        InsuranceDetailsResponse response = doctorService.addInsuranceDetails(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/doctors/{id}/insurance-details/{insId}")
                .buildAndExpand(id, response.uuid())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping({"/{id}/insurance-details"})
    public ResponseEntity<List<InsuranceDetailsResponse>> getInsuranceDetails(@PathVariable("id") UUID id) {
        log.info("REST request to get insurance details for Doctor ID: {}", id);
        return ResponseEntity.ok(doctorService.getInsuranceDetails(id));
    }

    @DeleteMapping({"/{id}/insurance-details/{insuranceId}"})
    public ResponseEntity<Void> deleteInsuranceDetails(
            @PathVariable("id") UUID id,
            @PathVariable("insuranceId") UUID insuranceId
    ) {
        log.info("REST request to delete insurance details ID: {} for Doctor ID: {}", insuranceId, id);
        doctorService.deleteInsuranceDetails(id, insuranceId);
        return ResponseEntity.noContent().build();
    }
}
