package com.synechisveltiosi.clinicpulse.payment.application.port.out;

import com.synechisveltiosi.clinicpulse.payment.domain.model.Money;

import java.util.UUID;

public interface PricingPort {
    TrustedPrice priceFor(UUID appointmentId);

    record TrustedPrice(Money total, String pricingVersion, String feeBreakdownSnapshot) {
    }
}
