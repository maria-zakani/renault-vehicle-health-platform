package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.dto.RecallCampaign;
import com.renault.vehicleanalysis.dto.RecallCampaignResponse;
import com.renault.vehicleanalysis.entity.VehicleAlert;
import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import com.renault.vehicleanalysis.repository.VehicleAlertRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class AlertDetectionService {

    private final VehicleAlertRepository vehicleAlertRepository;

    public AlertDetectionService(
            VehicleAlertRepository vehicleAlertRepository) {
        this.vehicleAlertRepository = vehicleAlertRepository;
    }

    public List<VehicleAlert> detectAndSave(
            TelemetryReceivedEvent event,
            RecallCampaignResponse recallResponse) {

        List<VehicleAlert> alerts = new ArrayList<>();
        Instant now = Instant.now();

        // Tire pressure
        if (event.tirePressure().compareTo(
                new BigDecimal("1.8")) < 0) {

            alerts.add(new VehicleAlert(
                    event.vin(),
                    "LOW_TIRE_PRESSURE",
                    "HIGH",
                    "Tire pressure is below 1.8 bar",
                    now
            ));
        }

        // Battery voltage
        if (event.batteryVoltage().compareTo(
                new BigDecimal("12.0")) < 0) {

            alerts.add(new VehicleAlert(
                    event.vin(),
                    "LOW_BATTERY",
                    "MEDIUM",
                    "Battery voltage is below 12V",
                    now
            ));
        }

        // Engine temperature
        if (event.engineTemperature().compareTo(
                new BigDecimal("110.0")) > 0) {

            alerts.add(new VehicleAlert(
                    event.vin(),
                    "HIGH_ENGINE_TEMPERATURE",
                    "HIGH",
                    "Engine temperature exceeds 110°C",
                    now
            ));
        }

        // Fuel level
        if (event.fuelLevel() < 10) {

            alerts.add(new VehicleAlert(
                    event.vin(),
                    "LOW_FUEL",
                    "LOW",
                    "Fuel level is below 10%",
                    now
            ));
        }

        // Error codes
        if (event.errorCodes() != null) {
            for (String errorCode : event.errorCodes()) {
                alerts.add(new VehicleAlert(
                        event.vin(),
                        "ERROR_CODE",
                        "HIGH",
                        "Vehicle error code detected: " + errorCode,
                        now
                ));
            }
        }

        // Critical recall campaigns
        if (recallResponse != null
                && recallResponse.campaigns() != null) {

            for (RecallCampaign campaign : recallResponse.campaigns()) {

                if (campaign.active()
                        && "CRITICAL".equalsIgnoreCase(
                        campaign.severity())) {

                    alerts.add(new VehicleAlert(
                            event.vin(),
                            "RECALL_CAMPAIGN",
                            "CRITICAL",
                            "Active critical recall: "
                                    + campaign.campaignId()
                                    + " - "
                                    + campaign.description(),
                            now
                    ));
                }
            }
        }

        return vehicleAlertRepository.saveAll(alerts);
    }
}
