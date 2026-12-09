package com.renault.telemetry.kafka;

import com.renault.telemetry.event.TelemetryReceivedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TelemetryProducer {

    private static final String TOPIC = "telemetry.received";

    private final KafkaTemplate<String, TelemetryReceivedEvent> kafkaTemplate;

    public TelemetryProducer(
            KafkaTemplate<String, TelemetryReceivedEvent> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishTelemetry(TelemetryReceivedEvent event) {
        kafkaTemplate.send(TOPIC, event.vin(), event);
    }
}
