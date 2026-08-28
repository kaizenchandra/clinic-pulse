package com.synechisveltiosi.clinicpulse.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OAuth2LoginControllerTest {

    private final OAuth2LoginController controller = new OAuth2LoginController();

    @Test
    void redirectsGoogleProviderToSpringSecurityAuthorizationEndpoint() {
        var response = controller.login("google");

        assertEquals(302, response.getStatusCode().value());
        assertEquals("/oauth2/authorization/google", response.getHeaders().getLocation().toString());
    }

    @Test
    void rejectsClientIdUsedAsProviderName() {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> controller.login("123-example.apps.googleusercontent.com"));

        assertEquals(
                "Unsupported OAuth2 provider. Use one of: google, microsoft, apple; do not pass a client ID",
                exception.getMessage()
        );
    }
}
