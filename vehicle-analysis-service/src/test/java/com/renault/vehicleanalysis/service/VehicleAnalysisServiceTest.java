package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.dto.RecallCampaign;
import com.renault.vehicleanalysis.dto.RecallCampaignResponse;
import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import com.renault.vehicleanalysis.repository.VehicleAnalysisRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleAnalysisServiceTest {

    @Mock
    private HealthScoreCalculator healthScoreCalculator;

    @Mock
    private AlertDetectionService alertDetectionService;

    @Mock
    private VehicleAnalysisRepository vehicleAnalysisRepository;

    @Mock
    private RecallCampaignClient recallCampaignClient;

    private VehicleAnalysisService vehicleAnalysisService;

    @BeforeEach
    void setUp() {
        vehicleAnalysisService = new VehicleAnalysisService(
                healthScoreCalculator,
                alertDetectionService,
                vehicleAnalysisRepository,
                recallCampaignClient
        );
    }

    @Test
    void shouldAnalyzeTelemetryWithoutCriticalRecall() {
        TelemetryReceivedEvent event = createEvent();

        when(recallCampaignClient.getCampaigns(event.vin()))
                .thenReturn(new RecallCampaignResponse(event.vin(), List.of()));
        when(healthScoreCalculator.calculate(event, false)).thenReturn(90);

        vehicleAnalysisService.analyze(event);

        verify(healthScoreCalculator).calculate(event, false);
        verify(alertDetectionService).detectAndSave(event, new RecallCampaignResponse(event.vin(), List.of()));
        verify(vehicleAnalysisRepository).save(any(VehicleAnalysis.class));
    }

    @Test
    void shouldAnalyzeTelemetryWithCriticalRecall() {
        TelemetryReceivedEvent event = createEvent();

        RecallCampaignResponse recallResponse = new RecallCampaignResponse(
                event.vin(),
                List.of(new RecallCampaign("RECALL-001", "Airbag safety recall", "CRITICAL", true))
        );

        when(recallCampaignClient.getCampaigns(event.vin())).thenReturn(recallResponse);
        when(healthScoreCalculator.calculate(event, true)).thenReturn(70);

        vehicleAnalysisService.analyze(event);

        verify(healthScoreCalculator).calculate(event, true);
        verify(alertDetectionService).detectAndSave(event, recallResponse);
        verify(vehicleAnalysisRepository).save(any(VehicleAnalysis.class));
    }

    @Test
    void shouldSaveAnalysisWithCorrectValues() {
        TelemetryReceivedEvent event = createEvent();

        when(recallCampaignClient.getCampaigns(event.vin()))
                .thenReturn(new RecallCampaignResponse(event.vin(), List.of()));
        when(healthScoreCalculator.calculate(event, false)).thenReturn(85);

        vehicleAnalysisService.analyze(event);

        verify(vehicleAnalysisRepository).save(org.mockito.ArgumentMatchers.argThat(analysis ->
                analysis.getVin().equals(event.vin())
                        && analysis.getHealthScore() == 85
                        && analysis.getMileage().equals(event.mileage())
                        && analysis.getAnalysisDate() != null
        ));
    }

    @Test
    void shouldNotCallCalculatorWithCriticalRecallWhenRecallIsInactive() {
        TelemetryReceivedEvent event = createEvent();

        RecallCampaignResponse recallResponse = new RecallCampaignResponse(
                event.vin(),
                List.of(new RecallCampaign("RECALL-001", "Airbag safety recall", "CRITICAL", false))
        );

        when(recallCampaignClient.getCampaigns(event.vin())).thenReturn(recallResponse);
        when(healthScoreCalculator.calculate(event, false)).thenReturn(90);

        vehicleAnalysisService.analyze(event);

        verify(healthScoreCalculator).calculate(event, false);
    }

    private TelemetryReceivedEvent createEvent() {
        return new TelemetryReceivedEvent(
                1L,
                "VF1XXXXXXXXXXXXXX",
                150000L,
                new BigDecimal("2.5"),
                new BigDecimal("13.0"),
                new BigDecimal("90.0"),
                50,
                List.of(),
                Instant.now()
        );
    }
}
