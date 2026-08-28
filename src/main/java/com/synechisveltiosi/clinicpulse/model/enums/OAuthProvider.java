package com.synechisveltiosi.clinicpulse.model.enums;

import java.util.Locale;

public enum OAuthProvider {
    GOOGLE,
    MICROSOFT,
    APPLE;

    public static OAuthProvider fromRegistrationId(String registrationId) {
        if (registrationId == null || registrationId.isBlank()) {
            throw unsupportedProvider();
        }
        try {
            return valueOf(registrationId.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException exception) {
            throw unsupportedProvider();
        }
    }

    private static IllegalArgumentException unsupportedProvider() {
        return new IllegalArgumentException(
                "Unsupported OAuth2 provider. Use one of: google, microsoft, apple; do not pass a client ID"
        );
    }

    public String registrationId() {
        return name().toLowerCase(Locale.ROOT);
    }
}
