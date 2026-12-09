package com.renault.vehicleanalysis.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "vehicle_analysis")
@Getter
@NoArgsConstructor
public class VehicleAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 17)
    private String vin;

    @Column(nullable = false)
    private Integer healthScore;

    @Column(nullable = false)
    private Long mileage;

    @Column(nullable = false)
    private Instant analysisDate;

    public VehicleAnalysis(
            String vin,
            Integer healthScore,
            Long mileage,
            Instant analysisDate
    ) {
        this.vin = vin;
        this.healthScore = healthScore;
        this.mileage = mileage;
        this.analysisDate = analysisDate;
    }
}
