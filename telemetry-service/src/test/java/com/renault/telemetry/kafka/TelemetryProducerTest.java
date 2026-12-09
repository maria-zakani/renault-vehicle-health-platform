package com.renault.telemetry.kafka;

import com.renault.telemetry.event.TelemetryReceivedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;


class TelemetryProducerTest {

    private KafkaTemplate<String, TelemetryReceivedEvent> kafkaTemplate;
    private TelemetryProducer telemetryProducer;

    @BeforeEach
    void setUp() {
        kafkaTemplate = mock(KafkaTemplate.class);
        telemetryProducer = new TelemetryProducer(kafkaTemplate);
    }

    @Test
    void shouldPublishTelemetryToCorrectKafkaTopic() {

        TelemetryReceivedEvent event = new TelemetryReceivedEvent(
                1L,
                "VF1RFA00567891234",
                45000L,
                new BigDecimal("2.3"),
                new BigDecimal("12.6"),
                new BigDecimal("90.5"),
                65,
                List.of("P0300"),
                Instant.now()
        );

        telemetryProducer.publishTelemetry(event);

        verify(kafkaTemplate, times(1)).send(
                "telemetry.received",
                "VF1RFA00567891234",
                event
        );

        verifyNoMoreInteractions(kafkaTemplate);
    }
}
