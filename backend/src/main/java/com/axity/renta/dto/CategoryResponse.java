package com.axity.renta.dto;

import com.axity.renta.entity.VehicleCategory;

import java.math.BigDecimal;

public record CategoryResponse(Long id, String name, String description, BigDecimal dailyRate) {
    public static CategoryResponse from(VehicleCategory c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(), c.getDailyRate());
    }
}
