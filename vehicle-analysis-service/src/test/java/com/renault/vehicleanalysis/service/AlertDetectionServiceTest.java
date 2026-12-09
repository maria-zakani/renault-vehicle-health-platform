package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.dto.RecallCampaign;
import com.renault.vehicleanalysis.dto.RecallCampaignResponse;
import com.renault.vehicleanalysis.entity.VehicleAlert;
import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import com.renault.vehicleanalysis.repository.VehicleAlertRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertDetectionServiceTest {

    @Mock
    private VehicleAlertRepository vehicleAlertRepository;

    private AlertDetectionService alertDetectionService;

    @BeforeEach
    void setUp() {
        alertDetectionService = new AlertDetectionService(vehicleAlertRepository);
        when(vehicleAlertRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldDetectLowTirePressure() {
        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("1.5", "13.0", "90.0", 50, List.of()),
                null
        );

        assertEquals(1, alerts.size());
        assertEquals("LOW_TIRE_PRESSURE", alerts.get(0).getAlertType());
        assertEquals("HIGH", alerts.get(0).getSeverity());
        verify(vehicleAlertRepository).saveAll(anyList());
    }

    @Test
    void shouldDetectLowBattery() {
        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "11.5", "90.0", 50, List.of()),
                null
        );

        assertEquals(1, alerts.size());
        assertEquals("LOW_BATTERY", alerts.get(0).getAlertType());
        assertEquals("MEDIUM", alerts.get(0).getSeverity());
    }

    @Test
    void shouldDetectHighEngineTemperature() {
        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "13.0", "115.0", 50, List.of()),
                null
        );

        assertEquals(1, alerts.size());
        assertEquals("HIGH_ENGINE_TEMPERATURE", alerts.get(0).getAlertType());
        assertEquals("HIGH", alerts.get(0).getSeverity());
    }

    @Test
    void shouldDetectLowFuel() {
        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "13.0", "90.0", 5, List.of()),
                null
        );

        assertEquals(1, alerts.size());
        assertEquals("LOW_FUEL", alerts.get(0).getAlertType());
        assertEquals("LOW", alerts.get(0).getSeverity());
    }

    @Test
    void shouldDetectErrorCodes() {
        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "13.0", "90.0", 50, List.of("P0300", "P0420")),
                null
        );

        assertEquals(2, alerts.size());
        assertTrue(alerts.stream().allMatch(alert -> "ERROR_CODE".equals(alert.getAlertType())));
        assertTrue(alerts.stream().allMatch(alert -> "HIGH".equals(alert.getSeverity())));
    }

    @Test
    void shouldDetectCriticalRecall() {
        RecallCampaignResponse recallResponse = new RecallCampaignResponse(
                "VF1XXXXXXXXXXXXXX",
                List.of(new RecallCampaign("RECALL-001", "Airbag safety recall", "CRITICAL", true))
        );

        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "13.0", "90.0", 50, List.of()),
                recallResponse
        );

        assertEquals(1, alerts.size());
        assertEquals("RECALL_CAMPAIGN", alerts.get(0).getAlertType());
        assertEquals("CRITICAL", alerts.get(0).getSeverity());
    }

    @Test
    void shouldNotDetectInactiveCriticalRecall() {
        RecallCampaignResponse recallResponse = new RecallCampaignResponse(
                "VF1XXXXXXXXXXXXXX",
                List.of(new RecallCampaign("RECALL-001", "Airbag safety recall", "CRITICAL", false))
        );

        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "13.0", "90.0", 50, List.of()),
                recallResponse
        );

        assertTrue(alerts.isEmpty());
    }

    @Test
    void shouldNotDetectNonCriticalRecall() {
        RecallCampaignResponse recallResponse = new RecallCampaignResponse(
                "VF1XXXXXXXXXXXXXX",
                List.of(new RecallCampaign("RECALL-002", "Software update", "LOW", true))
        );

        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "13.0", "90.0", 50, List.of()),
                recallResponse
        );

        assertTrue(alerts.isEmpty());
    }

    @Test
    void shouldHandleNullRecallResponse() {
        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("2.5", "13.0", "90.0", 50, List.of()),
                null
        );

        assertTrue(alerts.isEmpty());
    }

    @Test
    void shouldDetectMultipleAlerts() {
        List<VehicleAlert> alerts = alertDetectionService.detectAndSave(
                createEvent("1.5", "11.5", "115.0", 5, List.of("P0300")),
                null
        );

        assertEquals(5, alerts.size());
    }

    private TelemetryReceivedEvent createEvent(
            String tirePressure,
            String batteryVoltage,
            String engineTemperature,
            int fuelLevel,
            List<String> errorCodes
    ) {
        return new TelemetryReceivedEvent(
                1L,
                "VF1XXXXXXXXXXXXXX",
                150000L,
                new BigDecimal(tirePressure),
                new BigDecimal(batteryVoltage),
                new BigDecimal(engineTemperature),
                fuelLevel,
                errorCodes,
                Instant.now()
        );
    }
}
