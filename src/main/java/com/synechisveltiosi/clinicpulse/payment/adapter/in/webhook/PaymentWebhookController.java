package com.synechisveltiosi.clinicpulse.payment.adapter.in.webhook;

import com.synechisveltiosi.clinicpulse.payment.application.WebhookProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/webhooks/payments")
@RequiredArgsConstructor
public class PaymentWebhookController {
    private final WebhookProcessingService service;

    @PostMapping("/{provider}")
    public ResponseEntity<Void> receive(@PathVariable String provider, @RequestHeader("X-Webhook-Signature") String signature, @RequestHeader("X-Webhook-Timestamp") String timestamp, @RequestBody byte[] raw) {
        UUID id = service.accept(provider, raw, signature, timestamp);
        service.processAsync(id);
        return ResponseEntity.accepted().build();
    }
}
