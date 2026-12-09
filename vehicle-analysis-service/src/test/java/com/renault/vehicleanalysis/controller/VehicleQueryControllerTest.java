package com.renault.vehicleanalysis.controller;

import com.renault.vehicleanalysis.dto.HealthReportResponse;
import com.renault.vehicleanalysis.dto.VehicleAlertResponse;
import com.renault.vehicleanalysis.service.VehicleQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VehicleQueryController.class)
class VehicleQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleQueryService vehicleQueryService;

    @Test
    void shouldReturnHealthReport() throws Exception {
        String vin = "VF1XXXXXXXXXXXXXX";

        HealthReportResponse response = new HealthReportResponse(
                vin,
                85,
                150000L,
                Instant.parse("2026-12-08T10:00:00Z")
        );

        when(vehicleQueryService.getHealthReport(vin)).thenReturn(response);

        mockMvc.perform(get("/api/v1/vehicles/{vin}/health-report", vin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vin").value(vin))
                .andExpect(jsonPath("$.healthScore").value(85))
                .andExpect(jsonPath("$.mileage").value(150000));
    }

    @Test
    void shouldReturnVehicleAlerts() throws Exception {
        String vin = "VF1XXXXXXXXXXXXXX";

        List<VehicleAlertResponse> alerts = List.of(
                new VehicleAlertResponse(
                        vin,
                        "LOW_TIRE_PRESSURE",
                        "HIGH",
                        "Tire pressure is below 1.8 bar",
                        Instant.now()
                )
        );

        when(vehicleQueryService.getAlerts(vin)).thenReturn(alerts);

        mockMvc.perform(get("/api/v1/vehicles/{vin}/alerts", vin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vin").value(vin))
                .andExpect(jsonPath("$[0].alertType").value("LOW_TIRE_PRESSURE"))
                .andExpect(jsonPath("$[0].severity").value("HIGH"));
    }

    @Test
    void shouldReturnEmptyListWhenNoAlertsExist() throws Exception {
        String vin = "VF1XXXXXXXXXXXXXX";

        when(vehicleQueryService.getAlerts(vin)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/vehicles/{vin}/alerts", vin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnNotFoundWhenHealthReportDoesNotExist() throws Exception {
        String vin = "VF1XXXXXXXXXXXXXX";

        when(vehicleQueryService.getHealthReport(vin))
                .thenThrow(new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND
                ));

        mockMvc.perform(get("/api/v1/vehicles/{vin}/health-report", vin))
                .andExpect(status().isNotFound());
    }
}
