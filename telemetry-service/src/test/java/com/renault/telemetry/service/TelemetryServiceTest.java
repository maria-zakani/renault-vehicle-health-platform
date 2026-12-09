package com.renault.telemetry.service;

import com.renault.telemetry.dto.TelemetryRequest;
import com.renault.telemetry.dto.TelemetryResponse;
import com.renault.telemetry.entity.Telemetry;
import com.renault.telemetry.event.TelemetryReceivedEvent;
import com.renault.telemetry.kafka.TelemetryProducer;
import com.renault.telemetry.repository.TelemetryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TelemetryServiceTest {

    private TelemetryRepository telemetryRepository;
    private TelemetryProducer telemetryProducer;
    private TelemetryService telemetryService;

    @BeforeEach
    void setUp() {
        telemetryRepository = mock(TelemetryRepository.class);
        telemetryProducer = mock(TelemetryProducer.class);

        telemetryService = new TelemetryService(
                telemetryRepository,
                telemetryProducer
        );
    }

    @Test
    void shouldSaveTelemetryAndPublishEvent() {

        TelemetryRequest request = new TelemetryRequest(
                "VF1RFA00567891234",
                45000L,
                new BigDecimal("2.3"),
                new BigDecimal("12.6"),
                new BigDecimal("90.5"),
                65,
                List.of("P0300", "P0420"),
                Instant.parse("2026-12-08T10:00:00Z")
        );

        when(telemetryRepository.save(any(Telemetry.class)))
                .thenAnswer(invocation -> {
                    Telemetry telemetry = invocation.getArgument(0);
                    ReflectionTestUtils.setField(telemetry, "id", 42L);
                    return telemetry;
                });

        TelemetryResponse response =
                telemetryService.saveTelemetry(request);

        assertNotNull(response);
        assertEquals(42L, response.id());
        assertEquals(request.vin(), response.vin());
        assertEquals("RECEIVED", response.status());
        assertNotNull(response.receivedAt());

        verify(telemetryRepository, times(1))
                .save(any(Telemetry.class));

        verify(telemetryProducer, times(1))
                .publishTelemetry(any(TelemetryReceivedEvent.class));
    }

    @Test
    void shouldPublishEventWithCorrectTelemetryData() {

        TelemetryRequest request = new TelemetryRequest(
                "VF1RFA00567891234",
                45000L,
                new BigDecimal("2.3"),
                new BigDecimal("12.6"),
                new BigDecimal("90.5"),
                65,
                List.of("P0300"),
                Instant.parse("2026-12-08T10:00:00Z")
        );

        when(telemetryRepository.save(any(Telemetry.class)))
                .thenAnswer(invocation -> {
                    Telemetry telemetry = invocation.getArgument(0);
                    ReflectionTestUtils.setField(telemetry, "id", 42L);
                    return telemetry;
                });

        telemetryService.saveTelemetry(request);

        var captor =
                org.mockito.ArgumentCaptor.forClass(
                        TelemetryReceivedEvent.class
                );

        verify(telemetryProducer).publishTelemetry(captor.capture());

        TelemetryReceivedEvent event = captor.getValue();

        assertEquals(42L, event.telemetryId());
        assertEquals(request.vin(), event.vin());
        assertEquals(request.mileage(), event.mileage());
        assertEquals(request.tirePressure(), event.tirePressure());
        assertEquals(request.batteryVoltage(), event.batteryVoltage());
        assertEquals(request.engineTemperature(), event.engineTemperature());
        assertEquals(request.fuelLevel(), event.fuelLevel());
        assertEquals(request.errorCodes(), event.errorCodes());
        assertEquals(request.timestamp(), event.timestamp());
    }

    @Test
    void shouldUseEmptyErrorCodesWhenRequestHasNullErrorCodes() {

        TelemetryRequest request = new TelemetryRequest(
                "VF1RFA00567891234",
                45000L,
                new BigDecimal("2.3"),
                new BigDecimal("12.6"),
                new BigDecimal("90.5"),
                65,
                null,
                Instant.parse("2026-12-08T10:00:00Z")
        );

        when(telemetryRepository.save(any(Telemetry.class)))
                .thenAnswer(invocation -> {
                    Telemetry telemetry = invocation.getArgument(0);
                    ReflectionTestUtils.setField(telemetry, "id", 43L);
                    return telemetry;
                });

        telemetryService.saveTelemetry(request);

        var captor =
                org.mockito.ArgumentCaptor.forClass(
                        TelemetryReceivedEvent.class
                );

        verify(telemetryProducer).publishTelemetry(captor.capture());

        assertNotNull(captor.getValue().errorCodes());
        assertTrue(captor.getValue().errorCodes().isEmpty());
    }
}
