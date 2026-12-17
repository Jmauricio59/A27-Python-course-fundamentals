package com.axity.renta.dto;

import com.axity.renta.entity.VehicleStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleRequest(
        @NotBlank(message = "La placa es obligatoria") String plate,
        @NotBlank(message = "La marca es obligatoria") String brand,
        @NotBlank(message = "El modelo es obligatorio") String model,
        @NotNull(message = "El año es obligatorio") @Min(value = 1990, message = "Año inválido") Integer year,
        String color,
        @NotNull(message = "La categoría es obligatoria") Long categoryId,
        VehicleStatus status) {
}
