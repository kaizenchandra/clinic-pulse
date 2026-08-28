package com.synechisveltiosi.clinicpulse.controller;

import com.synechisveltiosi.clinicpulse.model.enums.OAuthProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth/oauth2")
public class OAuth2LoginController {

    @GetMapping("/{provider}")
    public ResponseEntity<Void> login(@PathVariable String provider) {
        OAuthProvider supportedProvider = OAuthProvider.fromRegistrationId(provider);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/oauth2/authorization/" + supportedProvider.registrationId())
                .build();
    }
}
