package com.example.CarPark.service;

import com.example.CarPark.entity.ParkingLog;
import com.example.CarPark.entity.ParkingSlot;
import com.example.CarPark.entity.Vehicle;
import com.example.CarPark.repository.ParkingLogRepository;
import com.example.CarPark.repository.ParkingSlotRepository;
import com.example.CarPark.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ParkingService {

    private final VehicleRepository vehicleRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingLogRepository parkingLogRepository;

    public ParkingService(VehicleRepository vehicleRepository, 
                         ParkingSlotRepository parkingSlotRepository,
                         ParkingLogRepository parkingLogRepository) {
        this.vehicleRepository = vehicleRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.parkingLogRepository = parkingLogRepository;
    }

    /**
     * Register a new vehicle in the system
     */
    @Transactional
    public Vehicle registerVehicle(String licensePlate, String ownerName) {
        Optional<Vehicle> existingVehicle = vehicleRepository.findByLicensePlate(licensePlate);
        
        if (existingVehicle.isPresent()) {
            throw new IllegalArgumentException("Vehicle with license plate " + licensePlate + " already registered");
        }
        
        Vehicle vehicle = new Vehicle(licensePlate, ownerName);
        return vehicleRepository.save(vehicle);
    }

    /**
     * Allocate the first available parking slot to a vehicle
     */
    @Transactional
    public ParkingLog allocateParkingSlot(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new IllegalArgumentException("Vehicle not found with id: " + vehicleId));
        
        // Check if vehicle already has an active parking session
        Optional<ParkingLog> activeParkingLog = parkingLogRepository.findByVehicleIdAndExitTimeIsNull(vehicleId);
        if (activeParkingLog.isPresent()) {
            throw new IllegalStateException("Vehicle already has an active parking session");
        }
        
        // Find first available parking slot
        List<ParkingSlot> availableSlots = parkingSlotRepository.findByAvailable(true);
        
        if (availableSlots.isEmpty()) {
            throw new IllegalStateException("No available parking slots");
        }
        
        ParkingSlot slot = availableSlots.get(0);
        slot.setAvailable(false);
        parkingSlotRepository.save(slot);
        
        // Create parking log entry
        ParkingLog parkingLog = new ParkingLog(vehicle, slot, LocalDateTime.now());
        return parkingLogRepository.save(parkingLog);
    }

    /**
     * Release a parking slot when a vehicle exits
     */
    @Transactional
    public ParkingLog releaseParkingSlot(Long vehicleId) {
        Optional<ParkingLog> activeParkingLog = parkingLogRepository.findByVehicleIdAndExitTimeIsNull(vehicleId);
        
        if (activeParkingLog.isEmpty()) {
            throw new IllegalArgumentException("No active parking session found for vehicle id: " + vehicleId);
        }
        
        ParkingLog parkingLog = activeParkingLog.get();
        parkingLog.setExitTime(LocalDateTime.now());
        parkingLogRepository.save(parkingLog);
        
        // Mark parking slot as available
        ParkingSlot slot = parkingLog.getParkingSlot();
        slot.setAvailable(true);
        parkingSlotRepository.save(slot);
        
        return parkingLog;
    }

    /**
     * Get all parking slots
     */
    public List<ParkingSlot> getAllParkingSlots() {
        return parkingSlotRepository.findAll();
    }

    /**
     * Get parking history for a vehicle
     */
    public List<ParkingLog> getVehicleParkingHistory(Long vehicleId) {
        return parkingLogRepository.findByVehicleId(vehicleId);
    }

    /**
     * Get all vehicles
     */
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    /**
     * Check if a vehicle is currently allocated to a parking slot
     */
    public boolean isVehicleAllocated(Long vehicleId) {
        Optional<ParkingLog> activeParkingLog = parkingLogRepository.findByVehicleIdAndExitTimeIsNull(vehicleId);
        return activeParkingLog.isPresent();
    }

    /**
     * Delete a vehicle
     */
    public void deleteVehicle(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found with ID: " + vehicleId));

        // Check if vehicle is currently allocated
        if (isVehicleAllocated(vehicleId)) {
            throw new IllegalArgumentException("Cannot delete vehicle that is currently allocated to a parking slot. Please release the slot first.");
        }

        // Delete all parking log history for this vehicle
        List<ParkingLog> parkingLogs = parkingLogRepository.findByVehicleId(vehicleId);
        parkingLogRepository.deleteAll(parkingLogs);

        // Now delete the vehicle
        vehicleRepository.delete(vehicle);
    }
}
