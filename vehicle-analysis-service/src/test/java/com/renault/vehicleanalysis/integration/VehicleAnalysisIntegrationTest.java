package com.renault.vehicleanalysis.integration;

import com.renault.vehicleanalysis.dto.RecallCampaignResponse;
import com.renault.vehicleanalysis.entity.VehicleAlert;
import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import com.renault.vehicleanalysis.repository.VehicleAlertRepository;
import com.renault.vehicleanalysis.repository.VehicleAnalysisRepository;
import com.renault.vehicleanalysis.service.RecallCampaignClient;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@SpringBootTest
@EmbeddedKafka(
        partitions = 1,
        topics = "telemetry.received",
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class VehicleAnalysisIntegrationTest {

    @Autowired
    private KafkaTemplate<String, TelemetryReceivedEvent> kafkaTemplate;

    @Autowired
    private VehicleAnalysisRepository vehicleAnalysisRepository;

    @Autowired
    private VehicleAlertRepository vehicleAlertRepository;

    @MockitoBean
    private RecallCampaignClient recallCampaignClient;

    @Test
    void shouldConsumeTelemetryAnalyzeVehicleAndSaveResults() throws Exception {
        String vin = "VF1INTEGRATION01";

        TelemetryReceivedEvent event = new TelemetryReceivedEvent(
                1L,
                vin,
                150000L,
                new BigDecimal("1.5"),
                new BigDecimal("13.0"),
                new BigDecimal("90.0"),
                50,
                List.of("P0300"),
                Instant.now()
        );

        when(recallCampaignClient.getCampaigns(vin))
                .thenReturn(new RecallCampaignResponse(vin, List.of()));

        kafkaTemplate.send("telemetry.received", vin, event).get();

        Awaitility.await()
                .atMost(Duration.ofSeconds(15))
                .untilAsserted(() -> {
                    Optional<VehicleAnalysis> analysisOptional = vehicleAnalysisRepository
                            .findTopByVinOrderByAnalysisDateDesc(vin);

                    assertTrue(analysisOptional.isPresent());

                    VehicleAnalysis analysis = analysisOptional.get();

                    List<VehicleAlert> alerts =
                            vehicleAlertRepository.findByVinOrderByDetectedAtDesc(vin);

                    assertEquals(75, analysis.getHealthScore());
                    assertEquals(150000L, analysis.getMileage());
                    assertEquals(2, alerts.size());
                });
    }
}
