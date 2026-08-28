package com.synechisveltiosi.clinicpulse.payment.adapter.in.web;

import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.CreateRefundRequest;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.RefundResponse;
import com.synechisveltiosi.clinicpulse.payment.application.RefundApplicationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments/{paymentId}/refunds")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class RefundController {
    private final RefundApplicationService service;

    @PostMapping
    public ResponseEntity<RefundResponse> create(@PathVariable UUID paymentId, @RequestHeader("Idempotency-Key") String key, @RequestHeader(value = "X-Correlation-Id", required = false) String correlation, @Valid @RequestBody CreateRefundRequest request, Authentication auth) {
        return ResponseEntity.status(201).body(service.create(paymentId, request, key, correlation == null ? UUID.randomUUID().toString() : correlation, auth));
    }

    @GetMapping
    public List<RefundResponse> list(@PathVariable UUID paymentId, Authentication auth) {
        return service.list(paymentId, auth);
    }
}
