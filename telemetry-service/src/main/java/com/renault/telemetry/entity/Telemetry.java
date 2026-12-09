package com.renault.telemetry.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "telemetry")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Telemetry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 17)
    private String vin;

    @Column(nullable = false)
    private Long mileage;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal tirePressure;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal batteryVoltage;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal engineTemperature;

    @Column(nullable = false)
    private Integer fuelLevel;

    @ElementCollection
    @CollectionTable(
            name = "telemetry_error_codes",
            joinColumns = @JoinColumn(name = "telemetry_id")
    )
    @Column(name = "error_code")
    private List<String> errorCodes = new ArrayList<>();

    @Column(nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private Instant receivedAt;

    public Telemetry(
            String vin,
            Long mileage,
            BigDecimal tirePressure,
            BigDecimal batteryVoltage,
            BigDecimal engineTemperature,
            Integer fuelLevel,
            List<String> errorCodes,
            Instant timestamp,
            Instant receivedAt
    ) {
        this.vin = vin;
        this.mileage = mileage;
        this.tirePressure = tirePressure;
        this.batteryVoltage = batteryVoltage;
        this.engineTemperature = engineTemperature;
        this.fuelLevel = fuelLevel;
        this.errorCodes = errorCodes == null
                ? new ArrayList<>()
                : new ArrayList<>(errorCodes);
        this.timestamp = timestamp;
        this.receivedAt = receivedAt;
    }
}
