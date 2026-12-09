package com.renault.vehicleanalysis.kafka;

import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import com.renault.vehicleanalysis.service.VehicleAnalysisService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TelemetryConsumer {

    private final VehicleAnalysisService vehicleAnalysisService;

    public TelemetryConsumer(VehicleAnalysisService vehicleAnalysisService) {
        this.vehicleAnalysisService = vehicleAnalysisService;
    }

    @KafkaListener(
            topics = "telemetry.received",
            groupId = "vehicle-analysis-group"
    )
    public void consume(TelemetryReceivedEvent event) {

        System.out.println("========== TELEMETRY RECEIVED ==========");
        System.out.println("VIN: " + event.vin());

        VehicleAnalysis analysis = vehicleAnalysisService.analyze(event);

        System.out.println("========== ANALYSIS COMPLETED ==========");
        System.out.println("VIN: " + analysis.getVin());
        System.out.println("Health Score: " + analysis.getHealthScore());
        System.out.println("========================================");

    }
}
