package com.renault.telemetry.repository;

import com.renault.telemetry.entity.Telemetry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TelemetryRepository extends JpaRepository<Telemetry, Long> {

    List<Telemetry> findByVinOrderByTimestampDesc(String vin);
}
