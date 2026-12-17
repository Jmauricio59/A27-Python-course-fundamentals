package com.axity.renta.service;

import com.axity.renta.dto.CustomerRequest;
import com.axity.renta.dto.CustomerResponse;
import com.axity.renta.entity.Customer;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.exception.ResourceNotFoundException;
import com.axity.renta.repository.CustomerRepository;
import com.axity.renta.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class CustomerServiceTest {

    private CustomerRepository customerRepository;
    private RentalRepository rentalRepository;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        customerRepository = Mockito.mock(CustomerRepository.class);
        rentalRepository = Mockito.mock(RentalRepository.class);
        service = new CustomerService(customerRepository, rentalRepository, TestData.CLOCK);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private CustomerRequest request(LocalDate birth) {
        return new CustomerRequest("  Juan Pérez ", "Reforma 100", birth, "5511112222");
    }

    @Test
    void createTrimsAndSavesAdultCustomer() {
        CustomerResponse res = service.create(request(LocalDate.of(1990, 3, 15)));
        assertEquals("Juan Pérez", res.fullName());
    }

    @Test
    void underageCustomerIsRejected() {
        assertThrows(BusinessException.class, () -> service.create(request(LocalDate.of(2010, 1, 1))));
    }

    @Test
    void exactlyEighteenTodayIsAllowed() {
        assertDoesNotThrow(() -> service.create(request(TestData.TODAY.minusYears(18))));
    }

    @Test
    void cannotDeleteCustomerWithRentals() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(TestData.customer(1L)));
        when(rentalRepository.existsByCustomerId(1L)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.delete(1L));
    }

    @Test
    void findUnknownCustomerReturnsNotFound() {
        when(customerRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }
}
