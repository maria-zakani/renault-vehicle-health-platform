package com.renault.telemetry.integration;

import com.renault.telemetry.kafka.TelemetryProducer;
import com.renault.telemetry.repository.TelemetryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TelemetryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TelemetryRepository telemetryRepository;

    @MockitoBean
    private TelemetryProducer telemetryProducer;

    @Test
    void shouldReceiveAndPersistTelemetry() throws Exception {
        String vin = "VF1RFA00567891234";

        String requestJson = """
                {
                    "vin": "VF1RFA00567891234",
                    "mileage": 45000,
                    "tirePressure": 2.3,
                    "batteryVoltage": 12.6,
                    "engineTemperature": 90.5,
                    "fuelLevel": 65,
                    "errorCodes": ["P0300"],
                    "timestamp": "2026-12-08T10:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/v1/telemetry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.vin").value(vin))
                .andExpect(jsonPath("$.status").value("RECEIVED"));

        var savedTelemetries =
                telemetryRepository.findByVinOrderByTimestampDesc(vin);

        assertEquals(1, savedTelemetries.size());

        var savedTelemetry = savedTelemetries.get(0);

        assertEquals(vin, savedTelemetry.getVin());
        assertEquals(45000L, savedTelemetry.getMileage());
        assertEquals(65, savedTelemetry.getFuelLevel());
        assertNotNull(savedTelemetry.getId());

        verify(telemetryProducer, times(1))
                .publishTelemetry(any());
    }

    @Test
    void shouldNotPersistTelemetryWhenRequestIsInvalid() throws Exception {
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
                .andExpect(status().isBadRequest());

        assertTrue(
                telemetryRepository
                        .findByVinOrderByTimestampDesc("INVALID")
                        .isEmpty()
        );

        verifyNoInteractions(telemetryProducer);
    }
}
