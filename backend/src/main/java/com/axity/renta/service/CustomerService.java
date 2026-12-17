package com.axity.renta.service;

import com.axity.renta.dto.CustomerRequest;
import com.axity.renta.dto.CustomerResponse;
import com.axity.renta.entity.Customer;
import com.axity.renta.exception.BusinessException;
import com.axity.renta.exception.ResourceNotFoundException;
import com.axity.renta.repository.CustomerRepository;
import com.axity.renta.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class CustomerService {

    /** Regla de negocio (supuesto): el cliente debe ser mayor de edad. */
    public static final int MIN_AGE = 18;

    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;
    private final Clock clock;

    public CustomerService(CustomerRepository customerRepository, RentalRepository rentalRepository, Clock clock) {
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return CustomerResponse.from(getOrThrow(id));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        validateAge(request.birthDate());
        Customer customer = new Customer();
        apply(customer, request);
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        validateAge(request.birthDate());
        Customer customer = getOrThrow(id);
        apply(customer, request);
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = getOrThrow(id);
        if (rentalRepository.existsByCustomerId(id)) {
            throw new BusinessException("No se puede eliminar un cliente con rentas registradas");
        }
        customerRepository.delete(customer);
    }

    private Customer getOrThrow(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
    }

    private void validateAge(LocalDate birthDate) {
        int age = Period.between(birthDate, LocalDate.now(clock)).getYears();
        if (age < MIN_AGE) {
            throw new BusinessException("El cliente debe ser mayor de " + MIN_AGE + " años");
        }
    }

    private void apply(Customer c, CustomerRequest r) {
        c.setFullName(r.fullName().trim());
        c.setAddress(r.address().trim());
        c.setBirthDate(r.birthDate());
        c.setPhone(r.phone().trim());
    }
}
