package com.synechisveltiosi.clinicpulse.payment.domain.model;

import java.util.Map;
import java.util.Set;

public final class PaymentStatePolicy {
    private static final Map<PaymentStatus, Set<PaymentStatus>> ALLOWED = Map.of(
            PaymentStatus.CREATED, Set.of(PaymentStatus.PAYMENT_PENDING, PaymentStatus.CANCELLED),
            PaymentStatus.PAYMENT_PENDING, Set.of(PaymentStatus.PAID, PaymentStatus.FAILED, PaymentStatus.EXPIRED,
                    PaymentStatus.CANCELLED, PaymentStatus.REVIEW_REQUIRED),
            PaymentStatus.PAID, Set.of(PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.REFUNDED, PaymentStatus.REVIEW_REQUIRED),
            PaymentStatus.PARTIALLY_REFUNDED, Set.of(PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.REFUNDED,
                    PaymentStatus.REVIEW_REQUIRED),
            PaymentStatus.FAILED, Set.of(PaymentStatus.PAYMENT_PENDING, PaymentStatus.REVIEW_REQUIRED),
            PaymentStatus.EXPIRED, Set.of(PaymentStatus.REVIEW_REQUIRED),
            PaymentStatus.CANCELLED, Set.of(PaymentStatus.REVIEW_REQUIRED),
            PaymentStatus.REFUNDED, Set.of(PaymentStatus.REVIEW_REQUIRED),
            PaymentStatus.REVIEW_REQUIRED, Set.of(PaymentStatus.PAID, PaymentStatus.REFUNDED, PaymentStatus.CANCELLED)
    );

    private PaymentStatePolicy() {
    }

    public static void requireTransition(PaymentStatus from, PaymentStatus to) {
        if (from != to && !ALLOWED.getOrDefault(from, Set.of()).contains(to)) {
            throw new IllegalStateException("Invalid payment transition from " + from + " to " + to);
        }
    }
}
