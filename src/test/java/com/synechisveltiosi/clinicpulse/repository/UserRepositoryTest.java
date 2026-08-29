package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.flyway.enabled=false")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    private User createSampleUser(String username, String email) {
        return User.builder()
                .username(username)
                .email(email)
                .password("encodedSecretPassword")
                .firstName("Alice")
                .lastName("Wonderland")
                .role(Role.USER)
                .enabled(true)
                .build();
    }

    @Test
    @DisplayName("Save and find user by username and email")
    void saveAndFindUser() {
        User user = createSampleUser("alicew", "alice@example.com");
        User saved = userRepository.save(user);

        assertNotNull(saved.getUuid());
        assertNotNull(saved.getCreatedAt());

        Optional<User> foundByUsername = userRepository.findByUsername("alicew");
        assertTrue(foundByUsername.isPresent());
        assertEquals("alice@example.com", foundByUsername.get().getEmail());

        Optional<User> foundByEmail = userRepository.findByEmail("alice@example.com");
        assertTrue(foundByEmail.isPresent());
        assertEquals("alicew", foundByEmail.get().getUsername());

        assertTrue(userRepository.existsByUsernameIgnoreCase("ALICEW"));
        assertTrue(userRepository.existsByEmailIgnoreCase("ALICE@EXAMPLE.COM"));
    }

    @Test
    @DisplayName("Duplicate username triggers DataIntegrityViolationException")
    void duplicateUsername_throwsException() {
        User user1 = createSampleUser("sameuser", "email1@example.com");
        userRepository.saveAndFlush(user1);

        User user2 = createSampleUser("sameuser", "email2@example.com");
        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(user2));
    }

    @Test
    @DisplayName("Duplicate email triggers DataIntegrityViolationException")
    void duplicateEmail_throwsException() {
        User user1 = createSampleUser("user1", "same@example.com");
        userRepository.saveAndFlush(user1);

        User user2 = createSampleUser("user2", "same@example.com");
        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(user2));
    }
}
