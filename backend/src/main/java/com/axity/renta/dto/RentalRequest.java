package com.axity.renta.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RentalRequest(
        @NotNull(message = "El cliente es obligatorio") Long customerId,
        @NotNull(message = "El vehículo es obligatorio") Long vehicleId,
        @NotNull(message = "La fecha de inicio es obligatoria") LocalDate startDate,
        @NotNull(message = "La fecha final prevista es obligatoria") LocalDate expectedEndDate,
        String notes) {
}
