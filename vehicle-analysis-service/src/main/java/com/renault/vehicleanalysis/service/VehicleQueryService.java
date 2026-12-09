package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.dto.HealthReportResponse;
import com.renault.vehicleanalysis.dto.VehicleAlertResponse;
import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.repository.VehicleAlertRepository;
import com.renault.vehicleanalysis.repository.VehicleAnalysisRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VehicleQueryService {

    private final VehicleAnalysisRepository analysisRepository;
    private final VehicleAlertRepository alertRepository;

    public VehicleQueryService(
            VehicleAnalysisRepository analysisRepository,
            VehicleAlertRepository alertRepository) {
        this.analysisRepository = analysisRepository;
        this.alertRepository = alertRepository;
    }

    public HealthReportResponse getHealthReport(String vin) {
        VehicleAnalysis analysis = analysisRepository
                .findTopByVinOrderByAnalysisDateDesc(vin)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No analysis found for VIN: " + vin
                ));

        return new HealthReportResponse(
                analysis.getVin(),
                analysis.getHealthScore(),
                analysis.getMileage(),
                analysis.getAnalysisDate()
        );
    }

    public List<VehicleAlertResponse> getAlerts(String vin) {
        return alertRepository.findByVinOrderByDetectedAtDesc(vin)
                .stream()
                .map(alert -> new VehicleAlertResponse(
                        alert.getVin(),
                        alert.getAlertType(),
                        alert.getSeverity(),
                        alert.getDescription(),
                        alert.getDetectedAt()
                ))
                .toList();
    }
}
