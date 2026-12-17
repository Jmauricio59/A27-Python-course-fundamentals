package com.axity.renta.service;

import com.axity.renta.dto.RentalRequest;
import com.axity.renta.dto.RentalResponse;
import com.axity.renta.dto.ReturnRequest;
import com.axity.renta.entity.Customer;
import com.axity.renta.entity.Employee;
import com.axity.renta.entity.Rental;
import com.axity.renta.entity.RentalStatus;
import com.axity.renta.entity.Vehicle;
import com.axity.renta.entity.VehicleStatus;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.exception.ResourceNotFoundException;
import com.axity.renta.pricing.PricingStrategy;
import com.axity.renta.repository.CustomerRepository;
import com.axity.renta.repository.EmployeeRepository;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Núcleo del negocio: rentas y devoluciones. */
@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;
    private final PricingStrategy pricingStrategy;
    private final Clock clock;

    public RentalService(RentalRepository rentalRepository, CustomerRepository customerRepository,
                         VehicleRepository vehicleRepository, EmployeeRepository employeeRepository,
                         PricingStrategy pricingStrategy, Clock clock) {
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
        this.pricingStrategy = pricingStrategy;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> findAll() {
        return rentalRepository.findAllByOrderByStartDateDesc().stream().map(RentalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> findActive() {
        return rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.ACTIVE)
                .stream().map(RentalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RentalResponse findById(Long id) {
        return RentalResponse.from(getOrThrow(id));
    }

    /** Registra una renta. El empleado se obtiene del usuario autenticado (token JWT). */
    @Transactional
    public RentalResponse create(RentalRequest request, String employeeUsername) {
        LocalDate today = LocalDate.now(clock);
        if (request.startDate().isBefore(today)) {
            throw new BusinessException("La fecha de inicio no puede ser anterior a hoy");
        }
        if (request.expectedEndDate().isBefore(request.startDate())) {
            throw new BusinessException("La fecha final no puede ser anterior a la fecha de inicio");
        }

        Employee employee = employeeRepository.findByUsername(employeeUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado " + employeeUsername + " no encontrado"));
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.customerId()));
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo", request.vehicleId()));

        ensureVehicleCanBeRented(vehicle);

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(request.startDate());
        rental.setExpectedEndDate(request.expectedEndDate());
        rental.setDailyRate(vehicle.getCategory().getDailyRate()); // tarifa congelada al momento de rentar
        rental.setStatus(RentalStatus.ACTIVE);
        rental.setVehicleStatusAtStart(vehicle.getStatus());
        rental.setNotes(request.notes());

        vehicle.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(vehicle);
        return RentalResponse.from(rentalRepository.save(rental));
    }

    /** Registra la devolución: cierra la renta, calcula el cobro y actualiza el estado del vehículo. */
    @Transactional
    public RentalResponse registerReturn(Long rentalId, ReturnRequest request) {
        Rental rental = getOrThrow(rentalId);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessException("La renta ya fue finalizada");
        }
        if (request.vehicleStatus() == VehicleStatus.RENTED) {
            throw new BusinessException("Al devolver, el estado del vehículo no puede ser RENTED");
        }
        LocalDate returnDate = request.returnDate() == null ? LocalDate.now(clock) : request.returnDate();
        if (returnDate.isBefore(rental.getStartDate())) {
            throw new BusinessException("La fecha de devolución no puede ser anterior al inicio de la renta");
        }

        rental.setActualReturnDate(returnDate);
        rental.setTotalAmount(pricingStrategy.calculate(rental.getDailyRate(), rental.getStartDate(), returnDate));
        rental.setStatus(RentalStatus.FINISHED);
        rental.setVehicleStatusAtReturn(request.vehicleStatus());
        if (request.notes() != null && !request.notes().isBlank()) {
            rental.setNotes(request.notes());
        }

        // Si regresa con fallas o a mantenimiento queda NO disponible; si está bien, se libera.
        Vehicle vehicle = rental.getVehicle();
        vehicle.setStatus(request.vehicleStatus());
        vehicleRepository.save(vehicle);
        return RentalResponse.from(rentalRepository.save(rental));
    }

    private void ensureVehicleCanBeRented(Vehicle vehicle) {
        switch (vehicle.getStatus()) {
            case RENTED -> throw new BusinessException("El vehículo ya está rentado");
            case FAULTY -> throw new BusinessException("El vehículo tiene fallas mecánicas y no está disponible");
            case MAINTENANCE -> throw new BusinessException("El vehículo está en mantenimiento y no está disponible");
            default -> { /* AVAILABLE */ }
        }
        if (rentalRepository.existsByVehicleIdAndStatus(vehicle.getId(), RentalStatus.ACTIVE)) {
            throw new BusinessException("El vehículo ya tiene una renta activa");
        }
    }

    private Rental getOrThrow(Long id) {
        return rentalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Renta", id));
    }
}
