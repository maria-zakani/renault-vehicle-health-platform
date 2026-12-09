package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.dto.RecallCampaignResponse;
import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import com.renault.vehicleanalysis.repository.VehicleAnalysisRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class VehicleAnalysisService {
    private final HealthScoreCalculator healthScoreCalculator;
    private final AlertDetectionService alertDetectionService;
    private final VehicleAnalysisRepository vehicleAnalysisRepository;
    private final RecallCampaignClient recallCampaignClient;

    public VehicleAnalysisService(
            HealthScoreCalculator healthScoreCalculator,
            AlertDetectionService alertDetectionService,
            VehicleAnalysisRepository vehicleAnalysisRepository,
            RecallCampaignClient recallCampaignClient) {

        this.healthScoreCalculator = healthScoreCalculator;
        this.alertDetectionService = alertDetectionService;
        this.vehicleAnalysisRepository = vehicleAnalysisRepository;
        this.recallCampaignClient = recallCampaignClient;
    }

    public VehicleAnalysis analyze(TelemetryReceivedEvent event) {

        // 1. Retrieve recall campaigns from external API
        RecallCampaignResponse recallResponse =
                recallCampaignClient.getCampaigns(event.vin());

        // 2. Check whether a critical recall is active
        boolean criticalRecallActive =
                recallResponse != null
                        && recallResponse.campaigns() != null
                        && recallResponse.campaigns().stream().anyMatch(
                        campaign -> campaign.active()
                                && "CRITICAL".equalsIgnoreCase(
                                campaign.severity())
                );

        // 3. Calculate health score
        int score = healthScoreCalculator.calculate(
                event,
                criticalRecallActive
        );

        // 4. Detect and save alerts
        alertDetectionService.detectAndSave(
                event,
                recallResponse
        );

        // 5. Save vehicle analysis
        VehicleAnalysis analysis = new VehicleAnalysis(
                event.vin(),
                score,
                event.mileage(),
                Instant.now()
        );

        return vehicleAnalysisRepository.save(analysis);
    }
}
