package com.axity.renta.entity;

/** Estado del vehículo. Solo AVAILABLE permite una nueva renta. */
public enum VehicleStatus {
    AVAILABLE, RENTED, MAINTENANCE, FAULTY
}
