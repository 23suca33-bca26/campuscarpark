package com.example.CarPark.controller;

import com.example.CarPark.entity.ParkingLog;
import com.example.CarPark.entity.ParkingSlot;
import com.example.CarPark.entity.Vehicle;
import com.example.CarPark.service.ParkingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ParkingController {

    private final ParkingService parkingService;
    private static final Logger logger = LoggerFactory.getLogger(ParkingController.class);

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    /**
     * Register a new vehicle
     * POST /api/vehicles/register
     */
    @PostMapping("/vehicles/register")
    public ResponseEntity<?> registerVehicle(@RequestBody Map<String, String> request) {
        try {
            String licensePlate = request.get("licensePlate");
            String ownerName = request.get("ownerName");

            if (licensePlate == null || licensePlate.isBlank() || ownerName == null || ownerName.isBlank()) {
                return ResponseEntity.badRequest().body("License plate and owner name are required");
            }

            Vehicle vehicle = parkingService.registerVehicle(licensePlate, ownerName);
            return ResponseEntity.status(HttpStatus.CREATED).body(vehicle);
        } catch (IllegalArgumentException e) {
            logger.warn("Bad request: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error registering vehicle", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error registering vehicle: " + e.getMessage());
        }
    }

    /**
     * View all parking slots
     * GET /api/parking-slots
     */
    @GetMapping("/parking-slots")
    public ResponseEntity<List<ParkingSlot>> getParkingSlots() {
        List<ParkingSlot> slots = parkingService.getAllParkingSlots();
        return ResponseEntity.ok(slots);
    }

    /**
     * Allocate a parking slot to a vehicle
     * POST /api/parking-slots/allocate
     */
    @PostMapping("/parking-slots/allocate")
    public ResponseEntity<?> allocateParkingSlot(@RequestBody Map<String, Long> request) {
        try {
            Long vehicleId = request.get("vehicleId");

            if (vehicleId == null) {
                return ResponseEntity.badRequest().body("Vehicle ID is required");
            }

            ParkingLog parkingLog = parkingService.allocateParkingSlot(vehicleId);
            return ResponseEntity.status(HttpStatus.CREATED).body(parkingLog);
        } catch (IllegalArgumentException e) {
            logger.warn("Bad request for allocation: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            logger.warn("Conflict for allocation: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error allocating parking slot", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error allocating parking slot: " + e.getMessage());
        }
    }

    /**
     * Release a parking slot when vehicle exits
     * POST /api/parking-slots/release
     */
    @PostMapping("/parking-slots/release")
    public ResponseEntity<?> releaseParkingSlot(@RequestBody Map<String, Long> request) {
        try {
            Long vehicleId = request.get("vehicleId");

            if (vehicleId == null) {
                return ResponseEntity.badRequest().body("Vehicle ID is required");
            }

            ParkingLog parkingLog = parkingService.releaseParkingSlot(vehicleId);
            return ResponseEntity.ok(parkingLog);
        } catch (IllegalArgumentException e) {
            logger.warn("Bad request for release: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error releasing parking slot", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error releasing parking slot: " + e.getMessage());
        }
    }

    /**
     * View all vehicles
     * GET /api/vehicles
     */
    @GetMapping("/vehicles")
    public ResponseEntity<?> getVehicles() {
        List<Vehicle> vehicles = parkingService.getAllVehicles();
        // Add allocation status to each vehicle
        List<Map<String, Object>> vehiclesWithStatus = vehicles.stream().map(vehicle -> {
            Map<String, Object> vehicleData = new HashMap<>();
            vehicleData.put("id", vehicle.getId());
            vehicleData.put("licensePlate", vehicle.getLicensePlate());
            vehicleData.put("ownerName", vehicle.getOwnerName());
            vehicleData.put("createdAt", vehicle.getCreatedAt());
            vehicleData.put("isAllocated", parkingService.isVehicleAllocated(vehicle.getId()));
            return vehicleData;
        }).toList();
        return ResponseEntity.ok(vehiclesWithStatus);
    }

    /**
     * Delete a vehicle
     * DELETE /api/vehicles/{vehicleId}
     */
    @DeleteMapping("/vehicles/{vehicleId}")
    public ResponseEntity<?> deleteVehicle(@PathVariable Long vehicleId) {
        try {
            parkingService.deleteVehicle(vehicleId);
            return ResponseEntity.ok("Vehicle deleted successfully");
        } catch (IllegalArgumentException e) {
            logger.warn("Bad request for delete: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error deleting vehicle", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting vehicle: " + e.getMessage());
        }
    }

    /**
     * Get parking history for a vehicle
     * GET /api/vehicles/{vehicleId}/history
     */
    @GetMapping("/vehicles/{vehicleId}/history")
    public ResponseEntity<?> getVehicleParkingHistory(@PathVariable Long vehicleId) {
        try {
            List<ParkingLog> history = parkingService.getVehicleParkingHistory(vehicleId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching parking history");
        }
    }

    /**
     * Health check endpoint
     * GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        return ResponseEntity.ok(response);
    }
}
