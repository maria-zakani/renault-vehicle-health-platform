package com.renault.vehicleanalysis.repository;

import com.renault.vehicleanalysis.entity.VehicleAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehicleAnalysisRepository extends JpaRepository<VehicleAnalysis, Long> {

    Optional<VehicleAnalysis> findTopByVinOrderByAnalysisDateDesc(String vin);
}
