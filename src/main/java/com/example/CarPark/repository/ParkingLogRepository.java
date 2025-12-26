package com.example.CarPark.repository;

import com.example.CarPark.entity.ParkingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingLogRepository extends JpaRepository<ParkingLog, Long> {
    
    List<ParkingLog> findByVehicleId(Long vehicleId);
    
    Optional<ParkingLog> findByVehicleIdAndExitTimeIsNull(Long vehicleId);
}
