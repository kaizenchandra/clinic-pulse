package com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway;

public class GatewayException extends RuntimeException {
    private final boolean ambiguous;

    public GatewayException(String message, boolean ambiguous, Throwable cause) {
        super(message, cause);
        this.ambiguous = ambiguous;
    }

    public GatewayException(String message, boolean ambiguous) {
        super(message);
        this.ambiguous = ambiguous;
    }

    public boolean isAmbiguous() {
        return ambiguous;
    }
}
