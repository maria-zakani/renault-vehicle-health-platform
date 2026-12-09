package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.dto.VehicleAlertResponse;
import com.renault.vehicleanalysis.entity.VehicleAlert;
import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.repository.VehicleAlertRepository;
import com.renault.vehicleanalysis.repository.VehicleAnalysisRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleQueryServiceTest {

    @Mock
    private VehicleAnalysisRepository vehicleAnalysisRepository;

    @Mock
    private VehicleAlertRepository vehicleAlertRepository;

    private VehicleQueryService vehicleQueryService;

    @BeforeEach
    void setUp() {
        vehicleQueryService = new VehicleQueryService(
                vehicleAnalysisRepository,
                vehicleAlertRepository
        );
    }

    @Test
    void shouldReturnHealthReport() {
        String vin = "VF1XXXXXXXXXXXXXX";
        VehicleAnalysis analysis = new VehicleAnalysis(
                vin,
                85,
                150000L,
                Instant.now()
        );

        when(vehicleAnalysisRepository.findTopByVinOrderByAnalysisDateDesc(vin))
                .thenReturn(Optional.of(analysis));

        var result = vehicleQueryService.getHealthReport(vin);

        assertEquals(vin, result.vin());
        assertEquals(85, result.healthScore());
        assertEquals(150000L, result.mileage());

        verify(vehicleAnalysisRepository).findTopByVinOrderByAnalysisDateDesc(vin);
    }

    @Test
    void shouldThrowExceptionWhenHealthReportDoesNotExist() {
        String vin = "VF1XXXXXXXXXXXXXX";

        when(vehicleAnalysisRepository.findTopByVinOrderByAnalysisDateDesc(vin))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> vehicleQueryService.getHealthReport(vin)
        );
    }

    @Test
    void shouldReturnVehicleAlerts() {
        String vin = "VF1XXXXXXXXXXXXXX";
        Instant firstDetectedAt = Instant.now();
        Instant secondDetectedAt = firstDetectedAt.plusSeconds(60);

        List<VehicleAlert> alerts = List.of(
                new VehicleAlert(
                        vin,
                        "LOW_TIRE_PRESSURE",
                        "HIGH",
                        "Tire pressure is below 1.8 bar",
                        firstDetectedAt
                ),
                new VehicleAlert(
                        vin,
                        "LOW_BATTERY",
                        "MEDIUM",
                        "Battery voltage is below 12V",
                        secondDetectedAt
                )
        );

        when(vehicleAlertRepository.findByVinOrderByDetectedAtDesc(vin))
                .thenReturn(alerts);

        List<VehicleAlertResponse> result = vehicleQueryService.getAlerts(vin);

        assertEquals(2, result.size());

        assertEquals(vin, result.get(0).vin());
        assertEquals("LOW_TIRE_PRESSURE", result.get(0).alertType());
        assertEquals("HIGH", result.get(0).severity());
        assertEquals("Tire pressure is below 1.8 bar", result.get(0).description());
        assertEquals(firstDetectedAt, result.get(0).detectedAt());

        assertEquals(vin, result.get(1).vin());
        assertEquals("LOW_BATTERY", result.get(1).alertType());
        assertEquals("MEDIUM", result.get(1).severity());
        assertEquals("Battery voltage is below 12V", result.get(1).description());
        assertEquals(secondDetectedAt, result.get(1).detectedAt());

        verify(vehicleAlertRepository).findByVinOrderByDetectedAtDesc(vin);
    }

    @Test
    void shouldReturnEmptyListWhenNoAlertsExist() {
        String vin = "VF1XXXXXXXXXXXXXX";

        when(vehicleAlertRepository.findByVinOrderByDetectedAtDesc(vin))
                .thenReturn(List.of());

        List<VehicleAlertResponse> result = vehicleQueryService.getAlerts(vin);

        assertEquals(0, result.size());

        verify(vehicleAlertRepository).findByVinOrderByDetectedAtDesc(vin);
    }
}