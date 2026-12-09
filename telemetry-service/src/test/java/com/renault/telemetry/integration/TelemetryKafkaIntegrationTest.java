package com.renault.telemetry.integration;

import com.renault.telemetry.event.TelemetryReceivedEvent;
import com.renault.telemetry.kafka.TelemetryProducer;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:kafka_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
        "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer"
})
@EmbeddedKafka(
        partitions = 1,
        topics = "telemetry.received",
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class TelemetryKafkaIntegrationTest {

    private static final String TOPIC = "telemetry.received";

    @Autowired
    private TelemetryProducer telemetryProducer;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Test
    void shouldPublishTelemetryEventToKafka() {
        TelemetryReceivedEvent event = new TelemetryReceivedEvent(
                42L,
                "VF1RFA00567891234",
                45000L,
                new BigDecimal("2.3"),
                new BigDecimal("12.6"),
                new BigDecimal("90.5"),
                65,
                List.of("P0300"),
                Instant.parse("2026-12-08T10:00:00Z")
        );

        Map<String, Object> consumerProperties = new HashMap<>();

        consumerProperties.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                embeddedKafkaBroker.getBrokersAsString()
        );
        consumerProperties.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "telemetry-integration-test"
        );
        consumerProperties.put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest"
        );
        consumerProperties.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class
        );
        consumerProperties.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                ByteArrayDeserializer.class
        );

        try (Consumer<String, byte[]> consumer =
                     new KafkaConsumer<>(consumerProperties)) {

            embeddedKafkaBroker.consumeFromAnEmbeddedTopic(
                    consumer,
                    TOPIC
            );

            telemetryProducer.publishTelemetry(event);

            ConsumerRecord<String, byte[]> record =
                    KafkaTestUtils.getSingleRecord(
                            consumer,
                            TOPIC,
                            Duration.ofSeconds(10)
                    );

            String message = new String(
                    record.value(),
                    StandardCharsets.UTF_8
            );

            assertEquals(event.vin(), record.key());
            assertTrue(message.contains(event.vin()));
            assertTrue(message.contains("P0300"));
            assertTrue(message.contains("45000"));
        }
    }
}
