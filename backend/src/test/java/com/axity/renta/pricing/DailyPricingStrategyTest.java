package com.axity.renta.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DailyPricingStrategyTest {

    private final DailyPricingStrategy strategy = new DailyPricingStrategy();
    private final BigDecimal rate = new BigDecimal("450.00");

    @Test
    void sameDayChargesOneDay() {
        LocalDate d = LocalDate.of(2026, 12, 18);
        assertEquals(0, new BigDecimal("450.00").compareTo(strategy.calculate(rate, d, d)));
    }

    @Test
    void chargesRatePerDay() {
        BigDecimal total = strategy.calculate(rate, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 21));
        assertEquals(0, new BigDecimal("1350.00").compareTo(total));
    }

    @Test
    void endBeforeStartIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.calculate(rate, LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 17)));
    }
}
