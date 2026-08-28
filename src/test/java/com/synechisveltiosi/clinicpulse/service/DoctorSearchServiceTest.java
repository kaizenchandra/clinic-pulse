package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.home.SearchDoctorApi.PageResponse;
import com.synechisveltiosi.clinicpulse.api.home.SearchDoctorApi.SearchDoctorResponse;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.ContactDetails;
import com.synechisveltiosi.clinicpulse.model.entity.doctor.Doctor;
import com.synechisveltiosi.clinicpulse.repository.DoctorRepository;
import com.synechisveltiosi.clinicpulse.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(DoctorSearchService.class)
class DoctorSearchServiceTest {
    @Autowired
    DoctorSearchService service;
    @Autowired
    DoctorRepository doctorRepository;
    @Autowired
    UserRepository userRepository;

    @Test
    void searchesByPincodeWithPaginationAndMultipleSortFields() {
        saveDoctor("alice", "Alice", "Zulu", "Cardiology", 8, "560001", 12.9716, 77.5946);
        saveDoctor("bob", "Bob", "Alpha", "Neurology", 8, "560001", 12.9720, 77.5950);
        saveDoctor("carol", "Carol", "Beta", "Dermatology", 15, "110001", 28.6139, 77.2090);

        PageResponse<SearchDoctorResponse> result = service.search(
                null, null, " 560001 ", null, 0, 10,
                List.of("yearsOfExperience,desc", "lastName,asc"));

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.content()).extracting(SearchDoctorResponse::lastName)
                .containsExactly("Alpha", "Zulu");
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();
    }

    @Test
    void searchesByCoordinatesAndExcludesDoctorsOutsideRadius() {
        saveDoctor("near", "Near", "Doctor", "General", 4, "560001", 12.9716, 77.5946);
        saveDoctor("far", "Far", "Doctor", "General", 9, "110001", 28.6139, 77.2090);

        PageResponse<SearchDoctorResponse> result = service.search(
                12.9716, 77.5946, null, 10.0, 0, 10, List.of("firstName,asc"));

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().getFirst().firstName()).isEqualTo("Near");
        assertThat(result.content().getFirst().distanceKm()).isZero();
    }

    @Test
    void rejectsAmbiguousLocationAndUnknownSortFields() {
        assertThatThrownBy(() -> service.search(12.9, 77.5, "560001", null, 0, 20, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("either pincode");
        assertThatThrownBy(() -> service.search(null, null, "560001", null, 0, 20, List.of("licenseNumber,asc")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported sort field");
    }

    private void saveDoctor(String username, String firstName, String lastName, String specialization,
                            int experience, String pincode, double latitude, double longitude) {
        User user = userRepository.save(User.builder()
                .username(username)
                .email(username + "@example.com")
                .password("{noop}password")
                .firstName(firstName)
                .lastName(lastName)
                .build());
        doctorRepository.save(Doctor.builder()
                .user(user)
                .specialization(specialization)
                .licenseNumber("LIC-" + username)
                .yearsOfExperience(experience)
                .contactDetails(ContactDetails.builder()
                        .postalCode(pincode)
                        .city("Bengaluru")
                        .latitude(BigDecimal.valueOf(latitude))
                        .longitude(BigDecimal.valueOf(longitude))
                        .build())
                .build());
        doctorRepository.flush();
    }
}
