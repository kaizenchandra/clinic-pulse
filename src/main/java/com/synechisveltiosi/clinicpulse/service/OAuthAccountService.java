package com.synechisveltiosi.clinicpulse.service;

import com.synechisveltiosi.clinicpulse.exception.DuplicateResourceException;
import com.synechisveltiosi.clinicpulse.model.entity.account.OAuthIdentity;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.enums.OAuthProvider;
import com.synechisveltiosi.clinicpulse.model.enums.Role;
import com.synechisveltiosi.clinicpulse.repository.OAuthIdentityRepository;
import com.synechisveltiosi.clinicpulse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OAuthAccountService {

    private final OAuthIdentityRepository identityRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User loadOrProvision(OAuthProvider provider, OAuth2User principal) {
        OAuthProfile profile = extractProfile(principal);

        return identityRepository.findByProviderAndProviderSubject(provider, profile.subject())
                .map(identity -> updateExistingIdentity(identity, profile))
                .orElseGet(() -> provisionUser(provider, profile));
    }

    private User updateExistingIdentity(OAuthIdentity identity, OAuthProfile profile) {
        identity.setLastLoginAt(Instant.now());
        identity.setEmailAtProvider(profile.email());
        identity.setEmailVerified(profile.emailVerified());
        identityRepository.save(identity);

        User user = identity.getUser();
        if (!user.isEnabled() || !user.isAccountNonLocked()) {
            throw new IllegalStateException("The local user account is disabled or locked");
        }
        // Force initialization while the transaction is active.
        user.getUsername();
        return user;
    }

    private User provisionUser(OAuthProvider provider, OAuthProfile profile) {
        if (profile.email() == null || profile.email().isBlank()) {
            throw new IllegalArgumentException("The OAuth2 provider did not supply an email address");
        }

        String normalizedEmail = profile.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException(
                    "An account already exists for this email. Sign in normally and link the provider from account settings."
            );
        }

        User user = User.builder()
                .username(uniqueUsername(provider, profile.subject()))
                .email(normalizedEmail)
                .password(passwordEncoder.encode(UUID.randomUUID() + ":" + UUID.randomUUID()))
                .firstName(normalizeName(profile.firstName(), "OAuth"))
                .lastName(normalizeName(profile.lastName(), "User"))
                .role(Role.USER)
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();
        User savedUser = userRepository.saveAndFlush(user);

        identityRepository.saveAndFlush(OAuthIdentity.builder()
                .user(savedUser)
                .provider(provider)
                .providerSubject(profile.subject())
                .emailAtProvider(normalizedEmail)
                .emailVerified(profile.emailVerified())
                .lastLoginAt(Instant.now())
                .build());
        return savedUser;
    }

    private OAuthProfile extractProfile(OAuth2User principal) {
        String subject = attribute(principal, "sub");
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("OAuth2 provider subject is missing");
        }

        String email = firstNonBlank(attribute(principal, "email"), attribute(principal, "preferred_username"));
        String firstName = firstNonBlank(attribute(principal, "given_name"), attribute(principal, "name"));
        String lastName = attribute(principal, "family_name");
        boolean emailVerified = booleanAttribute(principal, "email_verified");
        return new OAuthProfile(subject, email, firstName, lastName, emailVerified);
    }

    private String uniqueUsername(OAuthProvider provider, String subject) {
        String base = provider.registrationId() + "_" + sha256(subject).substring(0, 16);
        String candidate = base;
        int suffix = 1;
        while (userRepository.existsByUsernameIgnoreCase(candidate)) {
            candidate = base + "_" + suffix++;
        }
        return candidate;
    }

    private String normalizeName(String value, String fallback) {
        String normalized = value == null || value.isBlank() ? fallback : value.trim();
        return normalized.length() <= 100 ? normalized : normalized.substring(0, 100);
    }

    private String attribute(OAuth2User principal, String name) {
        Object value = principal.getAttributes().get(name);
        return value == null ? null : String.valueOf(value);
    }

    private boolean booleanAttribute(OAuth2User principal, String name) {
        Object value = principal.getAttributes().get(name);
        return value instanceof Boolean bool ? bool : Boolean.parseBoolean(String.valueOf(value));
    }

    private String firstNonBlank(String first, String second) {
        return first != null && !first.isBlank() ? first : second;
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private record OAuthProfile(
            String subject,
            String email,
            String firstName,
            String lastName,
            boolean emailVerified
    ) {
    }
}
