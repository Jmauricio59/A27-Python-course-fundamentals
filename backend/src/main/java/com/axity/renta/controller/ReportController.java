package com.axity.renta.controller;

import com.axity.renta.dto.RentalResponse;
import com.axity.renta.dto.VehicleAvailabilityReport;
import com.axity.renta.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/rentals")
    public List<RentalResponse> rentals(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.rentals(from, to);
    }

    @GetMapping("/active-rentals")
    public List<RentalResponse> activeRentals() {
        return service.activeRentals();
    }

    @GetMapping("/vehicle-availability")
    public VehicleAvailabilityReport vehicleAvailability() {
        return service.vehicleAvailability();
    }
}
