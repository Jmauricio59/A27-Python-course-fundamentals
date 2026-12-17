package com.axity.renta.dto;

import com.axity.renta.entity.Rental;
import com.axity.renta.entity.RentalStatus;
import com.axity.renta.entity.VehicleStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RentalResponse(Long id, Long customerId, String customerName, Long vehicleId, String vehiclePlate,
                             String vehicleDescription, String employeeName, LocalDate startDate,
                             LocalDate expectedEndDate, LocalDate actualReturnDate, BigDecimal dailyRate,
                             BigDecimal totalAmount, RentalStatus status, VehicleStatus vehicleStatusAtStart,
                             VehicleStatus vehicleStatusAtReturn, String notes) {
    public static RentalResponse from(Rental r) {
        return new RentalResponse(r.getId(), r.getCustomer().getId(), r.getCustomer().getFullName(),
                r.getVehicle().getId(), r.getVehicle().getPlate(),
                r.getVehicle().getBrand() + " " + r.getVehicle().getModel(), r.getEmployee().getFullName(),
                r.getStartDate(), r.getExpectedEndDate(), r.getActualReturnDate(), r.getDailyRate(),
                r.getTotalAmount(), r.getStatus(), r.getVehicleStatusAtStart(), r.getVehicleStatusAtReturn(),
                r.getNotes());
    }
}
