package com.synechisveltiosi.clinicpulse.payment.adapter.in.web;

import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.CreateAttemptRequest;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.CreatePaymentRequest;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.PaymentPage;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.PaymentResponse;
import com.synechisveltiosi.clinicpulse.payment.application.PaymentApplicationService;
import com.synechisveltiosi.clinicpulse.payment.application.PaymentQueryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {
    private final PaymentApplicationService commands;
    private final PaymentQueryService queries;

    @PostMapping("/appointments/{appointmentId}/payments")
    public ResponseEntity<PaymentResponse> create(@PathVariable UUID appointmentId, @RequestHeader("Idempotency-Key") String key, @RequestHeader(value = "X-Correlation-Id", required = false) String correlation, @Valid @RequestBody CreatePaymentRequest request, Authentication auth) {
        PaymentResponse r = commands.create(appointmentId, request, key, correlation(correlation), auth);
        return ResponseEntity.created(URI.create("/api/v1/payments/" + r.id())).body(r);
    }

    @PostMapping("/payments/{paymentId}/attempts")
    public ResponseEntity<PaymentResponse> attempt(@PathVariable UUID paymentId, @RequestHeader("Idempotency-Key") String key, @RequestHeader(value = "X-Correlation-Id", required = false) String correlation, @Valid @RequestBody CreateAttemptRequest request, Authentication auth) {
        return ResponseEntity.status(201).body(commands.createAttempt(paymentId, request, key, correlation(correlation), auth));
    }

    @GetMapping("/payments/{paymentId}")
    public PaymentResponse get(@PathVariable UUID paymentId, Authentication auth) {
        return queries.get(paymentId, auth);
    }

    @GetMapping("/appointments/{appointmentId}/payments")
    public PaymentPage list(@PathVariable UUID appointmentId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, Authentication auth) {
        return queries.list(appointmentId, page, size, auth);
    }

    @PostMapping("/payments/{paymentId}/attempts/{attemptId}/cancel")
    public PaymentResponse cancel(@PathVariable UUID paymentId, @PathVariable UUID attemptId, @RequestHeader("Idempotency-Key") String key, @RequestHeader(value = "X-Correlation-Id", required = false) String correlation, Authentication auth) {
        return commands.cancelAttempt(paymentId, attemptId, key, correlation(correlation), auth);
    }

    private String correlation(String value) {
        return value == null || value.isBlank() ? UUID.randomUUID().toString() : value;
    }
}
