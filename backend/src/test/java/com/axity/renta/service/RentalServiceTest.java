package com.axity.renta.service;

import com.axity.renta.dto.RentalRequest;
import com.axity.renta.dto.RentalResponse;
import com.axity.renta.dto.ReturnRequest;
import com.axity.renta.entity.Rental;
import com.axity.renta.entity.RentalStatus;
import com.axity.renta.entity.Vehicle;
import com.axity.renta.entity.VehicleStatus;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.exception.ResourceNotFoundException;
import com.axity.renta.pricing.DailyPricingStrategy;
import com.axity.renta.repository.CustomerRepository;
import com.axity.renta.repository.EmployeeRepository;
import com.axity.renta.repository.RentalRepository;
import com.axity.renta.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static com.axity.renta.service.TestData.TODAY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RentalServiceTest {

    private RentalRepository rentalRepository;
    private CustomerRepository customerRepository;
    private VehicleRepository vehicleRepository;
    private EmployeeRepository employeeRepository;
    private RentalService service;

    @BeforeEach
    void setUp() {
        rentalRepository = Mockito.mock(RentalRepository.class);
        customerRepository = Mockito.mock(CustomerRepository.class);
        vehicleRepository = Mockito.mock(VehicleRepository.class);
        employeeRepository = Mockito.mock(EmployeeRepository.class);
        service = new RentalService(rentalRepository, customerRepository, vehicleRepository, employeeRepository,
                new DailyPricingStrategy(), TestData.CLOCK);

        when(employeeRepository.findByUsername("admin")).thenReturn(Optional.of(TestData.employee()));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(TestData.customer(1L)));
        // save devuelve el mismo objeto que recibe
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private RentalRequest request(LocalDate start, LocalDate end) {
        return new RentalRequest(1L, 10L, start, end, null);
    }

    private Vehicle givenVehicle(VehicleStatus status) {
        Vehicle v = TestData.vehicle(10L, status);
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(v));
        return v;
    }

    private Rental activeRental(Vehicle vehicle, LocalDate start) {
        Rental r = new Rental();
        r.setId(100L);
        r.setCustomer(TestData.customer(1L));
        r.setVehicle(vehicle);
        r.setEmployee(TestData.employee());
        r.setStartDate(start);
        r.setExpectedEndDate(start.plusDays(3));
        r.setDailyRate(new BigDecimal("450.00"));
        r.setStatus(RentalStatus.ACTIVE);
        r.setVehicleStatusAtStart(VehicleStatus.AVAILABLE);
        vehicle.setStatus(VehicleStatus.RENTED);
        when(rentalRepository.findById(100L)).thenReturn(Optional.of(r));
        return r;
    }

    // ---------------------------------------------------------------- crear renta

    @Test
    void createRentalMarksVehicleAsRentedAndFreezesRate() {
        Vehicle v = givenVehicle(VehicleStatus.AVAILABLE);

        RentalResponse res = service.create(request(TODAY, TODAY.plusDays(3)), "admin");

        assertEquals(RentalStatus.ACTIVE, res.status());
        assertEquals(VehicleStatus.RENTED, v.getStatus());
        assertEquals(VehicleStatus.AVAILABLE, res.vehicleStatusAtStart());
        assertEquals(0, new BigDecimal("450.00").compareTo(res.dailyRate()));
        assertNull(res.totalAmount());
        verify(vehicleRepository).save(v);
    }

    @Test
    void cannotRentVehicleAlreadyRented() {
        givenVehicle(VehicleStatus.RENTED);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.create(request(TODAY, TODAY.plusDays(1)), "admin"));
        assertTrue(ex.getMessage().contains("rentado"));
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void cannotRentVehicleWithMechanicalFaults() {
        givenVehicle(VehicleStatus.FAULTY);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.create(request(TODAY, TODAY.plusDays(1)), "admin"));
        assertTrue(ex.getMessage().contains("fallas"));
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void cannotRentVehicleInMaintenance() {
        givenVehicle(VehicleStatus.MAINTENANCE);
        assertThrows(BusinessException.class, () -> service.create(request(TODAY, TODAY.plusDays(1)), "admin"));
    }

    @Test
    void cannotRentWhenAnActiveRentalAlreadyExists() {
        givenVehicle(VehicleStatus.AVAILABLE);
        when(rentalRepository.existsByVehicleIdAndStatus(10L, RentalStatus.ACTIVE)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.create(request(TODAY, TODAY.plusDays(1)), "admin"));
    }

    @Test
    void endDateBeforeStartDateIsRejected() {
        givenVehicle(VehicleStatus.AVAILABLE);
        assertThrows(BusinessException.class, () -> service.create(request(TODAY.plusDays(2), TODAY), "admin"));
    }

    @Test
    void startDateInThePastIsRejected() {
        givenVehicle(VehicleStatus.AVAILABLE);
        assertThrows(BusinessException.class,
                () -> service.create(request(TODAY.minusDays(1), TODAY.plusDays(1)), "admin"));
    }

    @Test
    void unknownCustomerOrVehicleReturnsNotFound() {
        givenVehicle(VehicleStatus.AVAILABLE);
        RentalRequest badCustomer = new RentalRequest(99L, 10L, TODAY, TODAY.plusDays(1), null);
        assertThrows(ResourceNotFoundException.class, () -> service.create(badCustomer, "admin"));

        RentalRequest badVehicle = new RentalRequest(1L, 99L, TODAY, TODAY.plusDays(1), null);
        assertThrows(ResourceNotFoundException.class, () -> service.create(badVehicle, "admin"));
    }

    @Test
    void unknownEmployeeIsRejected() {
        givenVehicle(VehicleStatus.AVAILABLE);
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(request(TODAY, TODAY.plusDays(1)), "nadie"));
    }

    // ------------------------------------------------------------------ devolución

    @Test
    void returnInGoodConditionReleasesVehicleAndCalculatesTotal() {
        Vehicle v = givenVehicle(VehicleStatus.RENTED);
        Rental r = activeRental(v, TODAY.minusDays(3));

        RentalResponse res = service.registerReturn(100L, new ReturnRequest(null, VehicleStatus.AVAILABLE, null));

        assertEquals(RentalStatus.FINISHED, res.status());
        assertEquals(TODAY, res.actualReturnDate());
        assertEquals(0, new BigDecimal("1350.00").compareTo(res.totalAmount())); // 3 días x 450
        assertEquals(VehicleStatus.AVAILABLE, v.getStatus());
        assertEquals(VehicleStatus.AVAILABLE, r.getVehicleStatusAtReturn());
    }

    @Test
    void returnWithFaultsKeepsVehicleUnavailable() {
        Vehicle v = givenVehicle(VehicleStatus.RENTED);
        activeRental(v, TODAY.minusDays(1));

        service.registerReturn(100L, new ReturnRequest(TODAY, VehicleStatus.FAULTY, "Falla en frenos"));

        assertEquals(VehicleStatus.FAULTY, v.getStatus());
    }

    @Test
    void sameDayReturnChargesOneDay() {
        Vehicle v = givenVehicle(VehicleStatus.RENTED);
        activeRental(v, TODAY);
        RentalResponse res = service.registerReturn(100L, new ReturnRequest(TODAY, VehicleStatus.AVAILABLE, null));
        assertEquals(0, new BigDecimal("450.00").compareTo(res.totalAmount()));
    }

    @Test
    void cannotReturnTwice() {
        Vehicle v = givenVehicle(VehicleStatus.RENTED);
        Rental r = activeRental(v, TODAY.minusDays(1));
        r.setStatus(RentalStatus.FINISHED);
        assertThrows(BusinessException.class,
                () -> service.registerReturn(100L, new ReturnRequest(null, VehicleStatus.AVAILABLE, null)));
    }

    @Test
    void returnStatusCannotBeRented() {
        Vehicle v = givenVehicle(VehicleStatus.RENTED);
        activeRental(v, TODAY.minusDays(1));
        assertThrows(BusinessException.class,
                () -> service.registerReturn(100L, new ReturnRequest(null, VehicleStatus.RENTED, null)));
    }

    @Test
    void returnDateBeforeStartIsRejected() {
        Vehicle v = givenVehicle(VehicleStatus.RENTED);
        activeRental(v, TODAY);
        assertThrows(BusinessException.class,
                () -> service.registerReturn(100L, new ReturnRequest(TODAY.minusDays(1), VehicleStatus.AVAILABLE, null)));
    }

    @Test
    void returnOfUnknownRentalReturnsNotFound() {
        when(rentalRepository.findById(555L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.registerReturn(555L, new ReturnRequest(null, VehicleStatus.AVAILABLE, null)));
    }
}
