package com.axity.renta.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Tarifa diaria x días de renta. Mínimo 1 día (si se devuelve el mismo día se cobra 1). */
@Component
public class DailyPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculate(BigDecimal dailyRate, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial");
        }
        long days = Math.max(1, ChronoUnit.DAYS.between(start, end));
        return dailyRate.multiply(BigDecimal.valueOf(days));
    }
}
