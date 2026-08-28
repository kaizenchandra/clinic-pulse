package com.synechisveltiosi.clinicpulse.controller;

import com.synechisveltiosi.clinicpulse.api.home.SearchDoctorApi.PageResponse;
import com.synechisveltiosi.clinicpulse.api.home.SearchDoctorApi.SearchDoctorResponse;
import com.synechisveltiosi.clinicpulse.service.DoctorSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/home")
@RequiredArgsConstructor
public class HomeController {
    private final DoctorSearchService doctorSearchService;

    @GetMapping("/doctors/search")
    public ResponseEntity<PageResponse<SearchDoctorResponse>> searchDoctors(
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) String pinCode,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) List<String> sort) {
        if (latitude != null && longitude != null && !latitude.equals(longitude)) {
            throw new IllegalArgumentException("latitude and longitude aliases must not conflict");
        }
        Double resolvedLatitude = latitude != null ? latitude : longitude;
        return ResponseEntity.ok(doctorSearchService.search(resolvedLatitude, longitude, pinCode, radiusKm, page, size, sort));
    }
}
