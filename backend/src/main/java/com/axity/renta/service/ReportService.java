package com.axity.renta.service;

import com.axity.renta.dto.RentalResponse;
import com.axity.renta.dto.VehicleAvailabilityReport;
import com.axity.renta.dto.VehicleResponse;
import com.axity.renta.entity.Rental;
import com.axity.renta.entity.RentalStatus;
import com.axity.renta.entity.VehicleStatus;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public ReportService(RentalRepository rentalRepository, VehicleRepository vehicleRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /** Rentas realizadas; from y to son opcionales (filtran por fecha de inicio). */
    @Transactional(readOnly = true)
    public List<RentalResponse> rentals(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return rentalRepository.findAllByOrderByStartDateDesc().stream().map(RentalResponse::from).toList();
        }
        LocalDate start = from == null ? LocalDate.of(1900, 1, 1) : from;
        LocalDate end = to == null ? LocalDate.of(2999, 12, 31) : to;
        if (end.isBefore(start)) {
            throw new BusinessException("El rango de fechas es inválido");
        }
        List<Rental> rentals = rentalRepository.findByStartDateBetweenOrderByStartDateDesc(start, end);
        return rentals.stream().map(RentalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> activeRentals() {
        return rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.ACTIVE)
                .stream().map(RentalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VehicleAvailabilityReport vehicleAvailability() {
        List<VehicleResponse> vehicles = vehicleRepository.findAll().stream().map(VehicleResponse::from).toList();
        return new VehicleAvailabilityReport(
                vehicleRepository.countByStatus(VehicleStatus.AVAILABLE),
                vehicleRepository.countByStatus(VehicleStatus.RENTED),
                vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE),
                vehicleRepository.countByStatus(VehicleStatus.FAULTY),
                vehicles);
    }
}
