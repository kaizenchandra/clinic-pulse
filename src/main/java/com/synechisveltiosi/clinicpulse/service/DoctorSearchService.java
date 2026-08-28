package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.home.SearchDoctorApi.PageResponse;
import com.synechisveltiosi.clinicpulse.api.home.SearchDoctorApi.SearchDoctorResponse;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.ContactDetails;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.Doctor;
import com.synechisveltiosi.clinicpulse.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Expression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DoctorSearchService {
    private static final double EARTH_RADIUS_KM = 6371.0088;
    private static final double DEFAULT_RADIUS_KM = 25.0;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Map<String, String> SORT_FIELDS = Map.of(
            "firstName", "user.firstName",
            "lastName", "user.lastName",
            "specialization", "specialization",
            "yearsOfExperience", "yearsOfExperience",
            "city", "contactDetails.city",
            "state", "contactDetails.state",
            "pincode", "contactDetails.postalCode"
    );

    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public PageResponse<SearchDoctorResponse> search(Double latitude, Double longitude, String pincode,
                                                       Double radiusKm, int page, int size, List<String> sort) {
        SearchLocation location = validate(latitude, longitude, pincode, radiusKm);
        PageRequest pageable = PageRequest.of(validatePage(page), validateSize(size), parseSort(sort));
        Page<Doctor> doctors = doctorRepository.findAll(location.specification(), pageable);
        List<SearchDoctorResponse> content = doctors.getContent().stream()
                .map(doctor -> toResponse(doctor, location))
                .toList();
        return new PageResponse<>(content, doctors.getNumber(), doctors.getSize(), doctors.getTotalElements(),
                doctors.getTotalPages(), doctors.isFirst(), doctors.isLast());
    }

    private SearchLocation validate(Double latitude, Double longitude, String pincode, Double radiusKm) {
        String normalizedPincode = pincode == null ? null : pincode.trim();
        boolean hasPincode = normalizedPincode != null && !normalizedPincode.isEmpty();
        boolean hasAnyCoordinate = latitude != null || longitude != null;
        if (hasPincode == hasAnyCoordinate) {
            throw new IllegalArgumentException("Provide either pincode or latitude and longitude");
        }
        if (hasAnyCoordinate && (latitude == null || longitude == null)) {
            throw new IllegalArgumentException("Latitude and longitude must be provided together");
        }
        if (latitude != null && (latitude < -90 || latitude > 90)) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude != null && (longitude < -180 || longitude > 180)) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        double effectiveRadius = radiusKm == null ? DEFAULT_RADIUS_KM : radiusKm;
        if (effectiveRadius <= 0 || effectiveRadius > 500) {
            throw new IllegalArgumentException("radiusKm must be greater than 0 and at most 500");
        }
        return new SearchLocation(latitude, longitude, normalizedPincode, effectiveRadius);
    }

    private int validatePage(int page) {
        if (page < 0) throw new IllegalArgumentException("page must be at least 0");
        return page;
    }

    private int validateSize(int size) {
        if (size < 1 || size > MAX_PAGE_SIZE) throw new IllegalArgumentException("size must be between 1 and 100");
        return size;
    }

    private Sort parseSort(List<String> sortValues) {
        List<Sort.Order> orders = new ArrayList<>();
        List<String> values = sortValues == null || sortValues.isEmpty()
                ? List.of("yearsOfExperience,desc") : sortValues;
        for (String value : values) {
            String[] parts = value.split(",", -1);
            String property = SORT_FIELDS.get(parts[0]);
            if (property == null) throw new IllegalArgumentException("Unsupported sort field: " + parts[0]);
            if (parts.length > 2) throw new IllegalArgumentException("Sort must use field,direction format");
            Sort.Direction direction;
            try {
                direction = parts.length == 1 ? Sort.Direction.ASC
                        : Sort.Direction.fromString(parts[1].toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Sort direction must be asc or desc");
            }
            orders.add(new Sort.Order(direction, property).nullsLast().ignoreCase());
        }
        orders.add(Sort.Order.asc("uuid"));
        return Sort.by(orders);
    }

    private SearchDoctorResponse toResponse(Doctor doctor, SearchLocation location) {
        ContactDetails contact = doctor.getContactDetails();
        Double distance = null;
        if (location.latitude != null && contact != null && contact.getLatitude() != null && contact.getLongitude() != null) {
            distance = haversine(location.latitude, location.longitude,
                    contact.getLatitude().doubleValue(), contact.getLongitude().doubleValue());
        }
        return new SearchDoctorResponse(doctor.getUuid(), doctor.getUser().getFirstName(), doctor.getUser().getLastName(),
                doctor.getSpecialization(), doctor.getYearsOfExperience(), contact == null ? null : contact.getCity(),
                contact == null ? null : contact.getState(), contact == null ? null : contact.getPostalCode(),
                contact == null ? null : contact.getLatitude(), contact == null ? null : contact.getLongitude(), distance);
    }

    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        double latDelta = Math.toRadians(lat2 - lat1);
        double lonDelta = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(latDelta / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(lonDelta / 2), 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private record SearchLocation(Double latitude, Double longitude, String pincode, double radiusKm) {
        Specification<Doctor> specification() {
            return (root, query, cb) -> {
                if (pincode != null) {
                    return cb.equal(cb.lower(root.get("contactDetails").get("postalCode")), pincode.toLowerCase(Locale.ROOT));
                }
                double latitudeDelta = radiusKm / 111.32;
                double longitudeDelta = radiusKm / (111.32 * Math.max(0.01, Math.cos(Math.toRadians(latitude))));
                Expression<Double> storedLatitude = root.get("contactDetails").get("latitude").as(Double.class);
                Expression<Double> storedLongitude = root.get("contactDetails").get("longitude").as(Double.class);
                Expression<Double> latitudeDifference = cb.diff(storedLatitude, latitude);
                Expression<Double> longitudeDifference = cb.prod(
                        cb.diff(storedLongitude, longitude), Math.cos(Math.toRadians(latitude)));
                Expression<Double> angularDistanceSquared = cb.sum(
                        cb.prod(latitudeDifference, latitudeDifference),
                        cb.prod(longitudeDifference, longitudeDifference));
                double radiusInDegrees = radiusKm / 111.32;
                return cb.and(
                        cb.between(root.get("contactDetails").get("latitude"), latitude - latitudeDelta, latitude + latitudeDelta),
                        cb.between(root.get("contactDetails").get("longitude"), longitude - longitudeDelta, longitude + longitudeDelta),
                        cb.le(angularDistanceSquared, radiusInDegrees * radiusInDegrees)
                );
            };
        }
    }
}
