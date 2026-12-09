package com.renault.vehicleanalysis.dto;

import java.time.Instant;

public record HealthReportResponse(
        String vin,
        int healthScore,
        Long mileage,
        Instant analysisDate
) {
}
