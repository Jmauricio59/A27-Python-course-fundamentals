package com.axity.renta.dto;

import com.axity.renta.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;

public record VehicleStatusRequest(@NotNull(message = "El estado es obligatorio") VehicleStatus status) {
}
