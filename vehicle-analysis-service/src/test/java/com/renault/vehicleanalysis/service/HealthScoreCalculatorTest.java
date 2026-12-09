package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthScoreCalculatorTest {

    private final HealthScoreCalculator calculator =
            new HealthScoreCalculator();

    @Test
    void shouldReturn100WhenVehicleHasNoIssues() {
        TelemetryReceivedEvent event = new TelemetryReceivedEvent(
                1L,
                "VF1RFA00567891234",
                45000L,
                new BigDecimal("2.3"),
                new BigDecimal("12.6"),
                new BigDecimal("90"),
                65,
                List.of(),
                Instant.now()
        );

        assertEquals(100, calculator.calculate(event));
    }

    @Test
    void shouldDeduct10PointsWhenMileageExceeds100000() {
        TelemetryReceivedEvent event = createEvent(
                150000L, "2.3", "12.6", "90", 65, List.of()
        );

        assertEquals(90, calculator.calculate(event));
    }

    @Test
    void shouldDeduct20PointsWhenMileageExceeds200000() {
        TelemetryReceivedEvent event = createEvent(
                250000L, "2.3", "12.6", "90", 65, List.of()
        );

        assertEquals(80, calculator.calculate(event));
    }

    @Test
    void shouldDeduct10PointsWhenTirePressureIsBelowThreshold() {
        TelemetryReceivedEvent event = createEvent(
                45000L, "1.5", "12.6", "90", 65, List.of()
        );

        assertEquals(90, calculator.calculate(event));
    }

    @Test
    void shouldDeduct15PointsWhenBatteryVoltageIsBelowThreshold() {
        TelemetryReceivedEvent event = createEvent(
                45000L, "2.3", "11.5", "90", 65, List.of()
        );

        assertEquals(85, calculator.calculate(event));
    }

    @Test
    void shouldDeduct20PointsWhenEngineTemperatureExceedsThreshold() {
        TelemetryReceivedEvent event = createEvent(
                45000L, "2.3", "12.6", "120", 65, List.of()
        );

        assertEquals(80, calculator.calculate(event));
    }

    @Test
    void shouldDeduct5PointsWhenFuelLevelIsBelowThreshold() {
        TelemetryReceivedEvent event = createEvent(
                45000L, "2.3", "12.6", "90", 5, List.of()
        );

        assertEquals(95, calculator.calculate(event));
    }

    @Test
    void shouldDeduct5PointsForEachErrorCode() {
        TelemetryReceivedEvent event = createEvent(
                45000L, "2.3", "12.6", "90", 65,
                List.of("P0301", "P0420")
        );

        assertEquals(90, calculator.calculate(event));
    }

    @Test
    void shouldDeduct20PointsWhenCriticalRecallIsActive() {
        TelemetryReceivedEvent event = createEvent(
                45000L, "2.3", "12.6", "90", 65, List.of()
        );

        assertEquals(80, calculator.calculate(event, true));
    }

    @Test
    void shouldNotDeductPointsWhenRecallIsNotCritical() {
        TelemetryReceivedEvent event = createEvent(
                45000L, "2.3", "12.6", "90", 65, List.of()
        );

        assertEquals(100, calculator.calculate(event, false));
    }

    @Test
    void shouldNeverReturnNegativeScore() {
        TelemetryReceivedEvent event = createEvent(
                250000L,
                "1.5",
                "11.5",
                "120",
                5,
                List.of("P0301", "P0420", "P0500", "P0600", "P0700",
                        "P0800", "P0900", "P1000")
        );

        assertEquals(0, calculator.calculate(event, true));
    }

    private TelemetryReceivedEvent createEvent(
            Long mileage,
            String tirePressure,
            String batteryVoltage,
            String engineTemperature,
            Integer fuelLevel,
            List<String> errorCodes) {

        return new TelemetryReceivedEvent(
                1L,
                "VF1RFA00567891234",
                mileage,
                new BigDecimal(tirePressure),
                new BigDecimal(batteryVoltage),
                new BigDecimal(engineTemperature),
                fuelLevel,
                errorCodes,
                Instant.now()
        );
    }
}
