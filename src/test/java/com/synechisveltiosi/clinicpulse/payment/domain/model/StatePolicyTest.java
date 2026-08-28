package com.synechisveltiosi.clinicpulse.payment.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatePolicyTest {
    @Test
    void permitsVerifiedSuccess() {
        assertDoesNotThrow(() -> PaymentStatePolicy.requireTransition(PaymentStatus.PAYMENT_PENDING, PaymentStatus.PAID));
        assertDoesNotThrow(() -> AttemptStatePolicy.requireTransition(AttemptStatus.PENDING, AttemptStatus.SUCCEEDED));
    }

    @Test
    void preventsRegression() {
        assertThrows(IllegalStateException.class, () -> PaymentStatePolicy.requireTransition(PaymentStatus.PAID, PaymentStatus.PAYMENT_PENDING));
        assertThrows(IllegalStateException.class, () -> AttemptStatePolicy.requireTransition(AttemptStatus.SUCCEEDED, AttemptStatus.PENDING));
    }
}
