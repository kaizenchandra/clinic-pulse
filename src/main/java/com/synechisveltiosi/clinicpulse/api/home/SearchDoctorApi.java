package com.synechisveltiosi.clinicpulse.api.home;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class SearchDoctorApi {
    private SearchDoctorApi() {
    }

    public record SearchDoctorResponse(
            UUID doctorId,
            String firstName,
            String lastName,
            String specialization,
            Integer yearsOfExperience,
            String city,
            String state,
            String pincode,
            BigDecimal latitude,
            BigDecimal longitude,
            Double distanceKm
    ) {
    }

    public record PageResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last
    ) {
    }
}
