package com.synechisveltiosi.clinicpulse.payment.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {
    @Test
    void convertsInrExactly() {
        Money m = Money.fromMajor(new BigDecimal("500.25"), "INR");
        assertEquals(50025, m.minor());
        assertEquals(new BigDecimal("500.25"), m.major());
    }

    @Test
    void rejectsFractionalPaise() {
        assertThrows(ArithmeticException.class, () -> Money.fromMajor(new BigDecimal("1.001"), "INR"));
    }

    @Test
    void rejectsNegative() {
        assertThrows(IllegalArgumentException.class, () -> new Money(-1, "INR"));
    }
}
