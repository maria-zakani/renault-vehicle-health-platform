package com.renault.vehicleanalysis.controller;

import com.renault.vehicleanalysis.dto.HealthReportResponse;
import com.renault.vehicleanalysis.dto.VehicleAlertResponse;
import com.renault.vehicleanalysis.service.VehicleQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleQueryController {

    private final VehicleQueryService vehicleQueryService;

    public VehicleQueryController(VehicleQueryService vehicleQueryService) {
        this.vehicleQueryService = vehicleQueryService;
    }

    @GetMapping("/{vin}/health-report")
    public HealthReportResponse getHealthReport(@PathVariable String vin) {
        return vehicleQueryService.getHealthReport(vin);
    }

    @GetMapping("/{vin}/alerts")
    public List<VehicleAlertResponse> getAlerts(@PathVariable String vin) {
        return vehicleQueryService.getAlerts(vin);
    }
}
