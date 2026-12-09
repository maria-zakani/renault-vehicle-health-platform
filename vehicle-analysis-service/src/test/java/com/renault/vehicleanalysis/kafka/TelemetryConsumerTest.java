package com.renault.vehicleanalysis.kafka;

import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import com.renault.vehicleanalysis.event.TelemetryReceivedEvent;
import com.renault.vehicleanalysis.service.VehicleAnalysisService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelemetryConsumerTest {

    @Mock
    private VehicleAnalysisService vehicleAnalysisService;

    @InjectMocks
    private TelemetryConsumer telemetryConsumer;

    @Test
    void shouldForwardReceivedTelemetryToAnalysisService() {
        TelemetryReceivedEvent event = new TelemetryReceivedEvent(
                1L,
                "VF1XXXXXXXXXXXXXX",
                150000L,
                new BigDecimal("2.5"),
                new BigDecimal("13.0"),
                new BigDecimal("90.0"),
                50,
                List.of("P0300"),
                Instant.now()
        );

        VehicleAnalysis analysis = new VehicleAnalysis(
                event.vin(),
                85,
                event.mileage(),
                Instant.now()
        );

        when(vehicleAnalysisService.analyze(event)).thenReturn(analysis);

        telemetryConsumer.consume(event);

        verify(vehicleAnalysisService).analyze(event);
        verifyNoMoreInteractions(vehicleAnalysisService);
    }
}
