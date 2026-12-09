package com.renault.telemetry.dto;

import java.time.Instant;

public record TelemetryResponse(
        Long id,
        String vin,
        String status,
        Instant receivedAt
) {
}
