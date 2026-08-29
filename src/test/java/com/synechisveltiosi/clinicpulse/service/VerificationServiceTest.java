package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.verification.VerificationApi.*;
import com.synechisveltiosi.clinicpulse.exception.VerificationException;
import com.synechisveltiosi.clinicpulse.model.entity.account.*;
import com.synechisveltiosi.clinicpulse.model.enums.VerificationType;
import com.synechisveltiosi.clinicpulse.repository.*;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VerificationServiceTest {
    private UserRepository users;
    private VerificationChallengeRepository challenges;
    private EmailService email;
    private SmsService sms;
    private VerificationService service;
    private User user;
    private final Instant now = Instant.parse("2026-08-29T10:00:00Z");

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class); challenges = mock(VerificationChallengeRepository.class);
        email = mock(EmailService.class); sms = mock(SmsService.class);
        @SuppressWarnings("unchecked") ObjectProvider<SmsService> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(sms);
        service = new VerificationService(users, challenges, email, provider, Clock.fixed(now, ZoneOffset.UTC),
                Duration.ofMinutes(5), Duration.ofMinutes(1), 5, "test-pepper");
        user = User.builder().uuid(UUID.randomUUID()).username("alice").email("alice@example.com").build();
        when(users.findById(user.getUuid())).thenReturn(Optional.of(user));
        when(challenges.findFirstByUserUuidAndTypeAndConsumedAtIsNullOrderByCreatedAtDesc(any(), any()))
                .thenReturn(Optional.empty());
    }

    @Test
    void emailOtpIsHashedAndSent() {
        service.requestEmailOtp(auth());
        ArgumentCaptor<VerificationChallenge> captor = ArgumentCaptor.forClass(VerificationChallenge.class);
        verify(challenges).save(captor.capture());
        assertEquals(64, captor.getValue().getCodeHash().length());
        verify(email).sendOtp(eq("alice@example.com"), matches("\\d{6}"), eq(5L));
    }

    @Test
    void mobileOtpIsSentBySmsAndBoundToUser() {
        service.requestMobileOtp(auth(), new MobileOtpRequest("+919876543210", DeliveryChannel.SMS));
        assertEquals("+919876543210", user.getMobileNumber());
        verify(sms).sendOtp(eq("+919876543210"), matches("\\d{6}"), eq(5L));
    }

    @Test
    void invalidOtpConsumesAnAttempt() {
        VerificationChallenge challenge = VerificationChallenge.builder().user(user).type(VerificationType.EMAIL)
                .destination(user.getEmail()).codeHash("0".repeat(64)).createdAt(now).expiresAt(now.plusSeconds(300)).build();
        when(challenges.findFirstByUserUuidAndTypeAndConsumedAtIsNullOrderByCreatedAtDesc(user.getUuid(), VerificationType.EMAIL))
                .thenReturn(Optional.of(challenge));
        assertThrows(VerificationException.class, () -> service.verify(auth(), VerificationType.EMAIL, "123456"));
        assertEquals(1, challenge.getAttempts());
        assertFalse(user.isEmailVerified());
    }

    private UsernamePasswordAuthenticationToken auth() {
        return UsernamePasswordAuthenticationToken.authenticated(user.getUuid().toString(), "n/a", List.of());
    }
}
