package com.axity.renta.service;

import com.axity.renta.dto.VehicleAvailabilityReport;
import com.axity.renta.entity.RentalStatus;
import com.axity.renta.entity.VehicleStatus;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportServiceTest {

    private RentalRepository rentalRepository;
    private VehicleRepository vehicleRepository;
    private ReportService service;

    @BeforeEach
    void setUp() {
        rentalRepository = Mockito.mock(RentalRepository.class);
        vehicleRepository = Mockito.mock(VehicleRepository.class);
        service = new ReportService(rentalRepository, vehicleRepository);
    }

    @Test
    void availabilityReportCountsEachStatus() {
        when(vehicleRepository.findAll()).thenReturn(List.of(TestData.vehicle(1L, VehicleStatus.AVAILABLE)));
        when(vehicleRepository.countByStatus(VehicleStatus.AVAILABLE)).thenReturn(3L);
        when(vehicleRepository.countByStatus(VehicleStatus.RENTED)).thenReturn(2L);
        when(vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE)).thenReturn(1L);
        when(vehicleRepository.countByStatus(VehicleStatus.FAULTY)).thenReturn(4L);

        VehicleAvailabilityReport report = service.vehicleAvailability();

        assertEquals(3, report.available());
        assertEquals(2, report.rented());
        assertEquals(1, report.maintenance());
        assertEquals(4, report.faulty());
        assertEquals(1, report.vehicles().size());
    }

    @Test
    void activeRentalsOnlyQueriesActiveStatus() {
        when(rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.ACTIVE)).thenReturn(List.of());
        assertTrue(service.activeRentals().isEmpty());
        verify(rentalRepository).findByStatusOrderByStartDateDesc(RentalStatus.ACTIVE);
    }

    @Test
    void invalidDateRangeIsRejected() {
        assertThrows(BusinessException.class,
                () -> service.rentals(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1)));
    }

    @Test
    void noFiltersReturnsAllRentals() {
        when(rentalRepository.findAllByOrderByStartDateDesc()).thenReturn(List.of());
        assertTrue(service.rentals(null, null).isEmpty());
        verify(rentalRepository).findAllByOrderByStartDateDesc();
    }
}
