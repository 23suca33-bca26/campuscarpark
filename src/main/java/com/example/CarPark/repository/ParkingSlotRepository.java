package com.example.CarPark.repository;

import com.example.CarPark.entity.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    
    Optional<ParkingSlot> findBySlotNumber(String slotNumber);
    
    List<ParkingSlot> findByAvailable(boolean available);
}
