package com.axity.renta.service;

import com.axity.renta.dto.VehicleRequest;
import com.axity.renta.dto.VehicleResponse;
import com.axity.renta.entity.Vehicle;
import com.axity.renta.entity.VehicleCategory;
import com.axity.renta.entity.VehicleStatus;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.exception.ResourceNotFoundException;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleCategoryRepository;
import com.axity.renta.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;
    private final RentalRepository rentalRepository;

    public VehicleService(VehicleRepository vehicleRepository, VehicleCategoryRepository categoryRepository,
                          RentalRepository rentalRepository) {
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll() {
        return vehicleRepository.findAll().stream().map(VehicleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> findAvailable() {
        return vehicleRepository.findByStatus(VehicleStatus.AVAILABLE).stream().map(VehicleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        return VehicleResponse.from(getOrThrow(id));
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        String plate = normalizePlate(request.plate());
        if (vehicleRepository.existsByPlate(plate)) {
            throw new BusinessException("Ya existe un vehículo con la placa " + plate);
        }
        VehicleStatus status = request.status() == null ? VehicleStatus.AVAILABLE : request.status();
        if (status == VehicleStatus.RENTED) {
            throw new BusinessException("El estado RENTED solo lo asigna una renta");
        }
        Vehicle vehicle = new Vehicle();
        apply(vehicle, request, plate);
        vehicle.setStatus(status);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = getOrThrow(id);
        String plate = normalizePlate(request.plate());
        if (vehicleRepository.existsByPlateAndIdNot(plate, id)) {
            throw new BusinessException("Ya existe un vehículo con la placa " + plate);
        }
        apply(vehicle, request, plate);
        if (request.status() != null && request.status() != vehicle.getStatus()) {
            changeStatusInternal(vehicle, request.status());
        }
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    /** Cambio manual de estado (ej. mandar a mantenimiento o marcar falla mecánica). */
    @Transactional
    public VehicleResponse changeStatus(Long id, VehicleStatus newStatus) {
        Vehicle vehicle = getOrThrow(id);
        changeStatusInternal(vehicle, newStatus);
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = getOrThrow(id);
        if (rentalRepository.existsByVehicleId(id)) {
            throw new BusinessException("No se puede eliminar un vehículo con rentas registradas");
        }
        vehicleRepository.delete(vehicle);
    }

    private void changeStatusInternal(Vehicle vehicle, VehicleStatus newStatus) {
        if (vehicle.getStatus() == VehicleStatus.RENTED) {
            throw new BusinessException("El vehículo tiene una renta activa; el estado se actualiza al devolverlo");
        }
        if (newStatus == VehicleStatus.RENTED) {
            throw new BusinessException("El estado RENTED solo lo asigna una renta");
        }
        vehicle.setStatus(newStatus);
    }

    private Vehicle getOrThrow(Long id) {
        return vehicleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehículo", id));
    }

    private String normalizePlate(String plate) {
        return plate.trim().toUpperCase();
    }

    private void apply(Vehicle v, VehicleRequest r, String plate) {
        VehicleCategory category = categoryRepository.findById(r.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", r.categoryId()));
        v.setPlate(plate);
        v.setBrand(r.brand().trim());
        v.setModel(r.model().trim());
        v.setYear(r.year());
        v.setColor(r.color() == null ? null : r.color().trim());
        v.setCategory(category);
    }
}
