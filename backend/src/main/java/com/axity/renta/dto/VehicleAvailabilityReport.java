package com.axity.renta.dto;

import java.util.List;

public record VehicleAvailabilityReport(long available, long rented, long maintenance, long faulty,
                                        List<VehicleResponse> vehicles) {
}
