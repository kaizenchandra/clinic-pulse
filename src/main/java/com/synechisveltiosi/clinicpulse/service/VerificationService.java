package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.api.verification.VerificationApi.*;
import com.synechisveltiosi.clinicpulse.exception.*;
import com.synechisveltiosi.clinicpulse.model.entity.account.*;
import com.synechisveltiosi.clinicpulse.model.enums.VerificationType;
import com.synechisveltiosi.clinicpulse.repository.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class VerificationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository users;
    private final VerificationChallengeRepository challenges;
    private final EmailService emailService;
    private final ObjectProvider<SmsService> smsService;
    private final Clock clock;
    private final Duration otpTtl;
    private final Duration resendDelay;
    private final int maxAttempts;
    private final String pepper;

    public VerificationService(UserRepository users, VerificationChallengeRepository challenges,
            EmailService emailService, ObjectProvider<SmsService> smsService,
            @Qualifier("clock") Clock clock,
            @Value("${verification.otp.ttl:PT5M}") Duration otpTtl,
            @Value("${verification.otp.resend-delay:PT1M}") Duration resendDelay,
            @Value("${verification.otp.max-attempts:5}") int maxAttempts,
            @Value("${verification.otp.pepper:local-verification-pepper-change-in-production}") String pepper) {
        this.users = users; this.challenges = challenges; this.emailService = emailService;
        this.smsService = smsService; this.clock = clock; this.otpTtl = otpTtl;
        this.resendDelay = resendDelay; this.maxAttempts = maxAttempts; this.pepper = pepper;
    }

    @Transactional
    public OtpIssuedResponse requestEmailOtp(Authentication authentication) {
        User user = currentUser(authentication);
        if (user.isEmailVerified()) throw new VerificationException("Email is already verified");
        return issue(user, VerificationType.EMAIL, user.getEmail(), DeliveryChannel.EMAIL);
    }

    @Transactional
    public OtpIssuedResponse requestMobileOtp(Authentication authentication, MobileOtpRequest request) {
        User user = currentUser(authentication);
        String mobile = request.mobileNumber().trim();
        if (users.existsByMobileNumberAndUuidNot(mobile, user.getUuid()))
            throw new VerificationException("Mobile number is already associated with another account");
        if (user.isMobileVerified() && mobile.equals(user.getMobileNumber()))
            throw new VerificationException("Mobile number is already verified");
        user.setMobileNumber(mobile);
        user.setMobileVerified(false);
        return issue(user, VerificationType.MOBILE, mobile, request.deliveryChannel());
    }

    @Transactional(noRollbackFor = VerificationException.class)
    public VerificationResponse verify(Authentication authentication, VerificationType type, String otp) {
        User user = currentUser(authentication);
        Instant now = clock.instant();
        VerificationChallenge challenge = challenges
                .findFirstByUserUuidAndTypeAndConsumedAtIsNullOrderByCreatedAtDesc(user.getUuid(), type)
                .orElseThrow(() -> new VerificationException("No active verification challenge"));
        if (!challenge.getExpiresAt().isAfter(now)) throw new VerificationException("OTP has expired; request a new one");
        if (challenge.getAttempts() >= maxAttempts) throw new VerificationException("OTP attempt limit exceeded; request a new one");
        challenge.setAttempts(challenge.getAttempts() + 1);
        if (!MessageDigest.isEqual(hash(otp).getBytes(StandardCharsets.US_ASCII),
                challenge.getCodeHash().getBytes(StandardCharsets.US_ASCII)))
            throw new VerificationException("Invalid OTP");
        challenge.setConsumedAt(now);
        if (type == VerificationType.EMAIL) user.setEmailVerified(true); else user.setMobileVerified(true);
        return new VerificationResponse(type.name(), true, mask(challenge.getDestination(), type));
    }

    private OtpIssuedResponse issue(User user, VerificationType type, String destination, DeliveryChannel channel) {
        Instant now = clock.instant();
        challenges.findFirstByUserUuidAndTypeAndConsumedAtIsNullOrderByCreatedAtDesc(user.getUuid(), type)
                .ifPresent(previous -> {
                    Instant nextAllowed = previous.getCreatedAt().plus(resendDelay);
                    if (nextAllowed.isAfter(now))
                        throw new TooManyRequestsException("Request another OTP after " + nextAllowed);
                    previous.setConsumedAt(now);
                });
        String otp = "%06d".formatted(RANDOM.nextInt(1_000_000));
        Instant expiresAt = now.plus(otpTtl);
        challenges.save(VerificationChallenge.builder().user(user).type(type).destination(destination)
                .codeHash(hash(otp)).createdAt(now).expiresAt(expiresAt).build());
        long minutes = Math.max(1, otpTtl.toMinutes());
        if (channel == DeliveryChannel.EMAIL) emailService.sendOtp(user.getEmail(), otp, minutes);
        else {
            SmsService sender = smsService.getIfAvailable();
            if (sender == null) throw new IllegalStateException("SMS provider is not configured");
            sender.sendOtp(destination, otp, minutes);
        }
        return new OtpIssuedResponse("Verification code sent", expiresAt, Math.toIntExact(resendDelay.toSeconds()));
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated())
            throw new InvalidCredentialsException("Authentication is required");
        String name = authentication.getName();
        try { return users.findById(UUID.fromString(name)).orElseThrow(() -> new ResourceNotFoundException("User not found")); }
        catch (IllegalArgumentException ignored) {
            return users.findByUsernameIgnoreCase(name).or(() -> users.findByEmailIgnoreCase(name))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        }
    }

    private String hash(String otp) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest((pepper + ':' + otp).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }

    private String mask(String value, VerificationType type) {
        if (type == VerificationType.EMAIL) {
            int at = value.indexOf('@');
            return value.substring(0, Math.min(2, at)) + "***" + value.substring(at);
        }
        return "***" + value.substring(Math.max(0, value.length() - 4));
    }
}
