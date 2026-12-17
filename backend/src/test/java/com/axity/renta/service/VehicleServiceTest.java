package com.axity.renta.service;

import com.axity.renta.dto.VehicleRequest;
import com.axity.renta.dto.VehicleResponse;
import com.axity.renta.entity.Vehicle;
import com.axity.renta.entity.VehicleStatus;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.exception.ResourceNotFoundException;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleCategoryRepository;
import com.axity.renta.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class VehicleServiceTest {

    private VehicleRepository vehicleRepository;
    private VehicleCategoryRepository categoryRepository;
    private RentalRepository rentalRepository;
    private VehicleService service;

    @BeforeEach
    void setUp() {
        vehicleRepository = Mockito.mock(VehicleRepository.class);
        categoryRepository = Mockito.mock(VehicleCategoryRepository.class);
        rentalRepository = Mockito.mock(RentalRepository.class);
        service = new VehicleService(vehicleRepository, categoryRepository, rentalRepository);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(TestData.category()));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private VehicleRequest request(String plate, VehicleStatus status) {
        return new VehicleRequest(plate, "Nissan", "March", 2022, "Blanco", 1L, status);
    }

    @Test
    void createDefaultsToAvailableAndNormalizesPlate() {
        VehicleResponse res = service.create(request("  abc-123 ", null));
        assertEquals("ABC-123", res.plate());
        assertEquals(VehicleStatus.AVAILABLE, res.status());
    }

    @Test
    void duplicatePlateIsRejected() {
        when(vehicleRepository.existsByPlate("ABC-123")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.create(request("abc-123", null)));
    }

    @Test
    void cannotCreateVehicleAsRented() {
        assertThrows(BusinessException.class, () -> service.create(request("XYZ-999", VehicleStatus.RENTED)));
    }

    @Test
    void unknownCategoryReturnsNotFound() {
        VehicleRequest bad = new VehicleRequest("XYZ-999", "Kia", "Rio", 2021, null, 99L, null);
        assertThrows(ResourceNotFoundException.class, () -> service.create(bad));
    }

    @Test
    void cannotChangeStatusOfRentedVehicle() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(TestData.vehicle(10L, VehicleStatus.RENTED)));
        assertThrows(BusinessException.class, () -> service.changeStatus(10L, VehicleStatus.MAINTENANCE));
    }

    @Test
    void cannotSetRentedManually() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(TestData.vehicle(10L, VehicleStatus.AVAILABLE)));
        assertThrows(BusinessException.class, () -> service.changeStatus(10L, VehicleStatus.RENTED));
    }

    @Test
    void markingVehicleAsFaultyMakesItUnavailable() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(TestData.vehicle(10L, VehicleStatus.AVAILABLE)));
        assertEquals(VehicleStatus.FAULTY, service.changeStatus(10L, VehicleStatus.FAULTY).status());
    }

    @Test
    void cannotDeleteVehicleWithRentalHistory() {
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(TestData.vehicle(10L, VehicleStatus.AVAILABLE)));
        when(rentalRepository.existsByVehicleId(10L)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.delete(10L));
    }

    @Test
    void findAvailableOnlyAsksForAvailableVehicles() {
        when(vehicleRepository.findByStatus(VehicleStatus.AVAILABLE))
                .thenReturn(List.of(TestData.vehicle(10L, VehicleStatus.AVAILABLE)));
        assertEquals(1, service.findAvailable().size());
    }
}
