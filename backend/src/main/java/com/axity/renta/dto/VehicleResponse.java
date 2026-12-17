package com.axity.renta.dto;

import com.axity.renta.entity.Vehicle;
import com.axity.renta.entity.VehicleStatus;

import java.math.BigDecimal;

public record VehicleResponse(Long id, String plate, String brand, String model, Integer year, String color,
                              Long categoryId, String categoryName, BigDecimal dailyRate, VehicleStatus status) {
    public static VehicleResponse from(Vehicle v) {
        return new VehicleResponse(v.getId(), v.getPlate(), v.getBrand(), v.getModel(), v.getYear(), v.getColor(),
                v.getCategory().getId(), v.getCategory().getName(), v.getCategory().getDailyRate(), v.getStatus());
    }
}
