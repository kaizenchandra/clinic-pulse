package com.synechisveltiosi.clinicpulse.payment.domain.model;

public enum PaymentStatus {
    CREATED, PAYMENT_PENDING, PAID, FAILED, EXPIRED, CANCELLED,
    PARTIALLY_REFUNDED, REFUNDED, REVIEW_REQUIRED
}
