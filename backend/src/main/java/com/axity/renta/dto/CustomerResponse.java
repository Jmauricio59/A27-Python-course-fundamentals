package com.axity.renta.dto;

import com.axity.renta.entity.Customer;

import java.time.LocalDate;

public record CustomerResponse(Long id, String fullName, String address, LocalDate birthDate, String phone) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getFullName(), c.getAddress(), c.getBirthDate(), c.getPhone());
    }
}
