package com.synechisveltiosi.clinicpulse.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.synechisveltiosi.clinicpulse.api.account.UserApi.AuthResponse;
import com.synechisveltiosi.clinicpulse.exception.DuplicateResourceException;
import com.synechisveltiosi.clinicpulse.mapper.UserMapper;
import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import com.synechisveltiosi.clinicpulse.model.enums.OAuthProvider;
import com.synechisveltiosi.clinicpulse.service.JwtTokenService;
import com.synechisveltiosi.clinicpulse.service.OAuthAccountService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final OAuthAccountService accountService;
    private final JwtTokenService jwtTokenService;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            throw new ServletException("Unexpected OAuth2 authentication type");
        }

        try {
            OAuthProvider provider = OAuthProvider.fromRegistrationId(oauthToken.getAuthorizedClientRegistrationId());
            User user = accountService.loadOrProvision(provider, oauthToken.getPrincipal());
            JwtTokenService.TokenDetails token = jwtTokenService.generateToken(user);
            AuthResponse authResponse = userMapper.toAuthResponse(user, token.token(), token.expiresAt());

            prepareResponse(response, HttpServletResponse.SC_OK, MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getOutputStream(), authResponse);
        } catch (DuplicateResourceException exception) {
            writeProblem(response, HttpServletResponse.SC_CONFLICT, "OAUTH_ACCOUNT_LINK_REQUIRED",
                    "An account already exists for this email; authenticate locally before linking the provider");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            writeProblem(response, HttpServletResponse.SC_BAD_REQUEST, "OAUTH_PROFILE_INVALID",
                    "The provider profile cannot be used to create or access an account");
        }
    }

    private void writeProblem(HttpServletResponse response, int status, String code, String detail) throws IOException {
        prepareResponse(response, status, MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), Map.of(
                "type", "https://clinicpulse.com/errors/" + code.toLowerCase(),
                "title", "OAuth2 Login Failed",
                "status", status,
                "code", code,
                "detail", detail,
                "timestamp", Instant.now().toString()
        ));
    }

    private void prepareResponse(HttpServletResponse response, int status, String contentType) {
        response.setStatus(status);
        response.setContentType(contentType);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
    }
}
