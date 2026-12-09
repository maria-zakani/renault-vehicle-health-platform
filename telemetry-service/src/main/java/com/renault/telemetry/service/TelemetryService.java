package com.renault.telemetry.service;

import com.renault.telemetry.dto.TelemetryRequest;
import com.renault.telemetry.dto.TelemetryResponse;
import com.renault.telemetry.entity.Telemetry;
import com.renault.telemetry.event.TelemetryReceivedEvent;
import com.renault.telemetry.kafka.TelemetryProducer;
import com.renault.telemetry.repository.TelemetryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class TelemetryService {

    private final TelemetryRepository telemetryRepository;

    private final TelemetryProducer telemetryProducer;

    public TelemetryService(TelemetryRepository telemetryRepository, TelemetryProducer telemetryProducer) {
        this.telemetryRepository = telemetryRepository;
        this.telemetryProducer = telemetryProducer;
    }

    @Transactional
    public TelemetryResponse saveTelemetry(TelemetryRequest request) {
        Telemetry telemetry = new Telemetry(
                request.vin(),
                request.mileage(),
                request.tirePressure(),
                request.batteryVoltage(),
                request.engineTemperature(),
                request.fuelLevel(),
                request.errorCodes(),
                request.timestamp(),
                Instant.now()
        );

        Telemetry savedTelemetry = telemetryRepository.save(telemetry);

        TelemetryReceivedEvent event = new TelemetryReceivedEvent(
                savedTelemetry.getId(),
                savedTelemetry.getVin(),
                savedTelemetry.getMileage(),
                savedTelemetry.getTirePressure(),
                savedTelemetry.getBatteryVoltage(),
                savedTelemetry.getEngineTemperature(),
                savedTelemetry.getFuelLevel(),
                savedTelemetry.getErrorCodes(),
                savedTelemetry.getTimestamp()
        );

        telemetryProducer.publishTelemetry(event);

        return new TelemetryResponse(
                savedTelemetry.getId(),
                savedTelemetry.getVin(),
                "RECEIVED",
                savedTelemetry.getReceivedAt()
        );
    }
}
