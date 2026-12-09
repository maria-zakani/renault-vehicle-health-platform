package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import org.springframework.stereotype.Service;

@Service
public class HealthScoreCalculator {

    public int calculate(TelemetryReceivedEvent event) {
        return calculate(event, false);
    }

    public int calculate(
            TelemetryReceivedEvent event,
            boolean criticalRecallActive) {

        int score = 100;

        // Mileage
        if (event.mileage() > 200_000) {
            score -= 20;
        } else if (event.mileage() > 100_000) {
            score -= 10;
        }

        // Tire pressure
        if (event.tirePressure().compareTo(
                new java.math.BigDecimal("1.8")) < 0) {
            score -= 10;
        }

        // Battery voltage
        if (event.batteryVoltage().compareTo(
                new java.math.BigDecimal("12.0")) < 0) {
            score -= 15;
        }

        // Engine temperature
        if (event.engineTemperature().compareTo(
                new java.math.BigDecimal("110.0")) > 0) {
            score -= 20;
        }

        // Fuel level
        if (event.fuelLevel() < 10) {
            score -= 5;
        }

        // Error codes
        if (event.errorCodes() != null) {
            score -= event.errorCodes().size() * 5;
        }

        // Critical recall campaign
        if (criticalRecallActive) {
            score -= 20;
        }

        return Math.max(0, Math.min(score, 100));
    }
}
