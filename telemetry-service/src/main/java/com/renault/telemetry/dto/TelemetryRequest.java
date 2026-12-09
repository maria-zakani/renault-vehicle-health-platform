package com.renault.telemetry.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "Vehicle telemetry data received from a connected Renault vehicle")
public record TelemetryRequest(
        @NotBlank
        @Size(min = 17, max = 17)
        @Schema(
                description = "Vehicle Identification Number",
                example = "VF1RFA00567891234"
        )
        String vin,

        @NotNull
        @PositiveOrZero
        @Schema(description = "Vehicle mileage in kilometers", example = "45000")
        Long mileage,

        @NotNull
        @DecimalMin("0.1")
        @Schema(description = "Tire pressure in bars", example = "2.3")
        BigDecimal tirePressure,

        @NotNull
        @DecimalMin("0.1")
        @Schema(description = "Battery voltage in volts", example = "12.6")
        BigDecimal batteryVoltage,

        @NotNull
        @Schema(description = "Engine temperature in Celsius", example = "90.5")
        BigDecimal engineTemperature,

        @NotNull
        @Min(0)
        @Max(100)
        @Schema(description = "Fuel level in percentage", example = "65")
        Integer fuelLevel,

        @Schema(description = "Vehicle diagnostic error codes", example = "[\"P0300\", \"P0420\"]")
        List<String> errorCodes,

        @NotNull
        @Schema(
                description = "Date and time when telemetry was recorded",
                example = "2026-12-04T16:00:00Z"
        )
        Instant timestamp
) {
}
