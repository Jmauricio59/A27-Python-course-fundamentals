package com.axity.renta.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Patrón Strategy: permite cambiar la forma de calcular el cobro sin tocar RentalService. */
public interface PricingStrategy {
    BigDecimal calculate(BigDecimal dailyRate, LocalDate start, LocalDate end);
}
