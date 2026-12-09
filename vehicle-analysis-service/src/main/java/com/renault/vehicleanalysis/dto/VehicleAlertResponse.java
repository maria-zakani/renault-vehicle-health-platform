package com.renault.vehicleanalysis.dto;

import java.time.Instant;

public record VehicleAlertResponse(String vin,
                                   String alertType,
                                   String severity,
                                   String description,
                                   Instant detectedAt) {
}
