package com.axity.renta.repository;

import com.axity.renta.entity.Rental;
import com.axity.renta.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findAllByOrderByStartDateDesc();

    List<Rental> findByStatusOrderByStartDateDesc(RentalStatus status);

    List<Rental> findByStartDateBetweenOrderByStartDateDesc(LocalDate from, LocalDate to);

    boolean existsByVehicleIdAndStatus(Long vehicleId, RentalStatus status);

    boolean existsByVehicleId(Long vehicleId);

    boolean existsByCustomerId(Long customerId);
}
