package com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway;

import com.synechisveltiosi.clinicpulse.payment.application.port.out.PaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;

/**
 * Provider boundary. It fails closed until endpoint contracts and signature rules are configured from actual provider documentation.
 */
public final class ProviderHttpPaymentGateway implements PaymentGateway {
    private final PaymentProperties p;

    public ProviderHttpPaymentGateway(PaymentProperties p) {
        this.p = p;
        if (p.gateway().baseUrl() == null || p.gateway().apiKey() == null || p.gateway().apiKey().isBlank())
            throw new IllegalStateException("Production gateway URL and API key are required");
    }

    private GatewayException undocumented() {
        return new GatewayException("Provider contract is not configured; use the sandbox profile or implement the documented provider mapping", false);
    }

    public AttemptResult createPaymentAttempt(CreateAttemptCommand c) {
        throw undocumented();
    }

    public AttemptResult getPaymentStatus(String a, String b, String c) {
        throw undocumented();
    }

    public AttemptResult cancelPayment(String a, String b) {
        throw undocumented();
    }

    public RefundResult createRefund(RefundCommand c) {
        throw undocumented();
    }

    public RefundResult getRefundStatus(String a, String b) {
        throw undocumented();
    }

    public WebhookEvent verifyAndParseWebhook(byte[] a, String b, String c) {
        throw undocumented();
    }

    public String provider() {
        return p.gateway().provider();
    }
}
