package com.renault.vehicleanalysis.repository;

import com.renault.vehicleanalysis.entity.VehicleAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleAlertRepository extends JpaRepository<VehicleAlert, Long> {

    List<VehicleAlert> findByVinOrderByDetectedAtDesc(String vin);
}
