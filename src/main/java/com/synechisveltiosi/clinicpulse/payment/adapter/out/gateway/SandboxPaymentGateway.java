package com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.domain.model.AttemptStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.RefundStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.UpiMode;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

public final class SandboxPaymentGateway implements PaymentGateway {
    private final PaymentProperties properties;
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    public SandboxPaymentGateway(PaymentProperties properties) {
        this.properties = properties;
    }

    public AttemptResult createPaymentAttempt(CreateAttemptCommand c) {
        String order = "sandbox_order_" + c.attemptId();
        URI action = c.upiMode() == UpiMode.INTENT ? URI.create("https://sandbox.invalid/upi/" + c.attemptId()) : null;
        String qr = c.upiMode() == UpiMode.QR ? "sandbox-transient:" + c.attemptId() : null;
        return new AttemptResult(AttemptStatus.PENDING, order, null, "pending", action, qr, c.correlationId());
    }

    public AttemptResult getPaymentStatus(String ref, String order, String key) {
        return new AttemptResult(AttemptStatus.PENDING, order, null, "pending", null, null, null);
    }

    public AttemptResult cancelPayment(String order, String key) {
        return new AttemptResult(AttemptStatus.CANCELLED, order, null, "cancelled", null, null, null);
    }

    public RefundResult createRefund(RefundCommand c) {
        return new RefundResult(RefundStatus.PENDING, "sandbox_refund_" + c.refundReference(), "pending");
    }

    public RefundResult getRefundStatus(String id, String key) {
        return new RefundResult(RefundStatus.PENDING, id, "pending");
    }

    public WebhookEvent verifyAndParseWebhook(byte[] raw, String signature, String timestamp) {
        long signedAt;
        try {
            signedAt = Long.parseLong(timestamp);
        } catch (Exception e) {
            throw new WebhookAuthenticationException("Invalid webhook timestamp");
        }
        if (Math.abs(Instant.now().getEpochSecond() - signedAt) > 300)
            throw new WebhookAuthenticationException("Webhook timestamp outside permitted clock skew");
        byte[] supplied;
        try {
            supplied = HexFormat.of().parseHex(signature);
        } catch (Exception e) {
            throw new WebhookAuthenticationException("Invalid webhook signature");
        }
        boolean valid = properties.gateway().webhookSecrets().stream().anyMatch(secret -> MessageDigest.isEqual(hmac(timestamp + ".", raw, secret), supplied));
        if (!valid) throw new WebhookAuthenticationException("Invalid webhook signature");
        try {
            JsonNode n = mapper.readTree(raw);
            return new WebhookEvent(required(n, "eventId"), required(n, "paymentReference"), text(n, "providerOrderId"), text(n, "providerPaymentId"), AttemptStatus.valueOf(required(n, "status")), n.hasNonNull("amountMinor") ? n.get("amountMinor").longValue() : null, text(n, "currency"), text(n, "merchantId"), Instant.parse(required(n, "occurredAt")));
        } catch (WebhookAuthenticationException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Malformed webhook payload");
        }
    }

    private byte[] hmac(String prefix, byte[] raw, String secret) {
        try {
            Mac m = Mac.getInstance("HmacSHA256");
            m.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            m.update(prefix.getBytes(StandardCharsets.UTF_8));
            return m.doFinal(raw);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private String required(JsonNode n, String f) {
        String v = text(n, f);
        if (v == null || v.isBlank()) throw new IllegalArgumentException("Missing webhook field: " + f);
        return v;
    }

    private String text(JsonNode n, String f) {
        return n.hasNonNull(f) ? n.get(f).asText() : null;
    }

    public String provider() {
        return properties.gateway().provider();
    }
}
