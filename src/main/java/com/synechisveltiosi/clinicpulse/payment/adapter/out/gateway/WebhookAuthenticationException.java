package com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway;

public class WebhookAuthenticationException extends RuntimeException {
    public WebhookAuthenticationException(String message) {
        super(message);
    }
}
