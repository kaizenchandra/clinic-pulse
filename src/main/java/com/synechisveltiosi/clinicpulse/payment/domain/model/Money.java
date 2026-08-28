package com.synechisveltiosi.clinicpulse.payment.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public record Money(long minor, String currency) {
    public Money {
        if (minor < 0) throw new IllegalArgumentException("Money cannot be negative");
        currency = Currency.getInstance(currency).getCurrencyCode();
    }

    public static Money fromMajor(BigDecimal value, String currency) {
        Currency unit = Currency.getInstance(currency);
        int scale = unit.getDefaultFractionDigits();
        long minor = value.movePointRight(scale).setScale(0, RoundingMode.UNNECESSARY).longValueExact();
        return new Money(minor, unit.getCurrencyCode());
    }

    public BigDecimal major() {
        return BigDecimal.valueOf(minor, Currency.getInstance(currency).getDefaultFractionDigits());
    }

    public void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) throw new IllegalArgumentException("Currency mismatch");
    }
}
