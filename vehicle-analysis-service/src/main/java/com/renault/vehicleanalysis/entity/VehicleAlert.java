package com.renault.vehicleanalysis.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "vehicle_alerts")
@Getter
@NoArgsConstructor
public class VehicleAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 17)
    private String vin;

    @Column(nullable = false)
    private String alertType;

    @Column(nullable = false)
    private String severity;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Instant detectedAt;

    public VehicleAlert(
            String vin,
            String alertType,
            String severity,
            String description,
            Instant detectedAt) {
        this.vin = vin;
        this.alertType = alertType;
        this.severity = severity;
        this.description = description;
        this.detectedAt = detectedAt;
    }
}
