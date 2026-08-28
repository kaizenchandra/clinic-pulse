package com.synechisveltiosi.clinicpulse.payment.application;

import org.springframework.http.HttpStatus;

public class PaymentException extends RuntimeException {
    private final String code;
    private final HttpStatus status;

    public PaymentException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public static PaymentException conflict(String c, String m) {
        return new PaymentException(c, m, HttpStatus.CONFLICT);
    }

    public static PaymentException notFound(String m) {
        return new PaymentException("PAYMENT_NOT_FOUND", m, HttpStatus.NOT_FOUND);
    }

    public String code() {
        return code;
    }

    public HttpStatus status() {
        return status;
    }
}
