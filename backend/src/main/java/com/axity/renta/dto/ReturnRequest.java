package com.axity.renta.dto;

import com.axity.renta.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** returnDate es opcional: si viene null se usa la fecha de hoy. */
public record ReturnRequest(LocalDate returnDate,
                            @NotNull(message = "El estado del vehículo al devolver es obligatorio") VehicleStatus vehicleStatus,
                            String notes) {
}
