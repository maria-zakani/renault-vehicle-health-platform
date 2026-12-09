package com.renault.vehicleanalysis.integration;

import com.renault.vehicleanalysis.entity.VehicleAlert;
import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.repository.VehicleAlertRepository;
import com.renault.vehicleanalysis.repository.VehicleAnalysisRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VehicleQueryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleAnalysisRepository vehicleAnalysisRepository;

    @Autowired
    private VehicleAlertRepository vehicleAlertRepository;

    @Test
    void shouldReturnHealthReport() throws Exception {
        String vin = "VF1RESTTEST00001";

        vehicleAnalysisRepository.save(
                new VehicleAnalysis(vin, 85, 120000L, Instant.now())
        );

        mockMvc.perform(get("/api/v1/vehicles/{vin}/health-report", vin)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vin").value(vin))
                .andExpect(jsonPath("$.healthScore").value(85))
                .andExpect(jsonPath("$.mileage").value(120000));
    }

    @Test
    void shouldReturnVehicleAlerts() throws Exception {
        String vin = "VF1ALERTTEST0001";

        vehicleAlertRepository.save(
                new VehicleAlert(
                        vin,
                        "LOW_TIRE_PRESSURE",
                        "HIGH",
                        "Tire pressure is below 1.8 bar",
                        Instant.now()
                )
        );

        mockMvc.perform(get("/api/v1/vehicles/{vin}/alerts", vin)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vin").value(vin))
                .andExpect(jsonPath("$[0].alertType").value("LOW_TIRE_PRESSURE"))
                .andExpect(jsonPath("$[0].severity").value("HIGH"));
    }

    @Test
    void shouldReturnNotFoundForUnknownVin() throws Exception {
        String vin = "VF1UNKNOWN000001";

        mockMvc.perform(get("/api/v1/vehicles/{vin}/health-report", vin)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
