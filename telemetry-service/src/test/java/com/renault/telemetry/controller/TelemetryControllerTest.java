package com.renault.telemetry.controller;

import com.renault.telemetry.dto.TelemetryResponse;
import com.renault.telemetry.exception.GlobalExceptionHandler;
import com.renault.telemetry.service.TelemetryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TelemetryController.class)
@Import(GlobalExceptionHandler.class)
class TelemetryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TelemetryService telemetryService;

    @Test
    void shouldReturn202WhenTelemetryIsValid() throws Exception {

        String vin = "VF1RFA00567891234";

        when(telemetryService.saveTelemetry(any()))
                .thenReturn(new TelemetryResponse(
                        1L,
                        vin,
                        "RECEIVED",
                        Instant.parse("2026-12-08T10:00:00Z")
                ));

        String requestJson = """
                {
                    "vin": "VF1RFA00567891234",
                    "mileage": 45000,
                    "tirePressure": 2.3,
                    "batteryVoltage": 12.6,
                    "engineTemperature": 90.5,
                    "fuelLevel": 65,
                    "errorCodes": ["P0300", "P0420"],
                    "timestamp": "2026-12-08T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/v1/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.vin").value(vin))
                .andExpect(jsonPath("$.status").value("RECEIVED"));

        verify(telemetryService, times(1))
                .saveTelemetry(any());
    }

    @Test
    void shouldReturn400WhenVinIsInvalid() throws Exception {

        String requestJson = """
                {
                    "vin": "INVALID",
                    "mileage": 45000,
                    "tirePressure": 2.3,
                    "batteryVoltage": 12.6,
                    "engineTemperature": 90.5,
                    "fuelLevel": 65,
                    "errorCodes": [],
                    "timestamp": "2026-12-08T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/v1/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.vin")
                        .exists());

        verifyNoInteractions(telemetryService);
    }

    @Test
    void shouldReturn400WhenMileageIsNegative() throws Exception {

        String requestJson = """
                {
                    "vin": "VF1RFA00567891234",
                    "mileage": -100,
                    "tirePressure": 2.3,
                    "batteryVoltage": 12.6,
                    "engineTemperature": 90.5,
                    "fuelLevel": 65,
                    "errorCodes": [],
                    "timestamp": "2026-12-08T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/v1/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.mileage")
                        .exists());

        verifyNoInteractions(telemetryService);
    }

    @Test
    void shouldReturn400WhenFuelLevelExceeds100() throws Exception {

        String requestJson = """
                {
                    "vin": "VF1RFA00567891234",
                    "mileage": 45000,
                    "tirePressure": 2.3,
                    "batteryVoltage": 12.6,
                    "engineTemperature": 90.5,
                    "fuelLevel": 120,
                    "errorCodes": [],
                    "timestamp": "2026-12-08T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/v1/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.fuelLevel")
                        .exists());

        verifyNoInteractions(telemetryService);
    }
}
