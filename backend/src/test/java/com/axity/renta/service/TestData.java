package com.axity.renta.service;

import com.axity.renta.entity.Customer;
import com.axity.renta.entity.Employee;
import com.axity.renta.entity.Vehicle;
import com.axity.renta.entity.VehicleCategory;
import com.axity.renta.entity.VehicleStatus;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Datos de apoyo para las pruebas unitarias. */
final class TestData {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 18);
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneId.of("UTC"));

    private TestData() {
    }

    static VehicleCategory category() {
        VehicleCategory c = new VehicleCategory();
        c.setId(1L);
        c.setName("Económico");
        c.setDailyRate(new BigDecimal("450.00"));
        return c;
    }

    static Vehicle vehicle(Long id, VehicleStatus status) {
        Vehicle v = new Vehicle();
        v.setId(id);
        v.setPlate("ABC-123");
        v.setBrand("Nissan");
        v.setModel("March");
        v.setYear(2022);
        v.setCategory(category());
        v.setStatus(status);
        return v;
    }

    static Customer customer(Long id) {
        Customer c = new Customer();
        c.setId(id);
        c.setFullName("Juan Pérez");
        c.setAddress("Reforma 100");
        c.setBirthDate(LocalDate.of(1990, 3, 15));
        c.setPhone("5511112222");
        return c;
    }

    static Employee employee() {
        Employee e = new Employee();
        e.setId(1L);
        e.setFullName("Empleado Demo");
        e.setUsername("admin");
        e.setRole("EMPLOYEE");
        return e;
    }
}
