package com.renault.vehicleanalysis.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TelemetryReceivedEvent(
        Long telemetryId,
        String vin,
        Long mileage,
        BigDecimal tirePressure,
        BigDecimal batteryVoltage,
        BigDecimal engineTemperature,
        Integer fuelLevel,
        List<String> errorCodes,
        Instant timestamp
) {
}
