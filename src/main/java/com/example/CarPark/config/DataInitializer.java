package com.example.CarPark.config;

import com.example.CarPark.entity.ParkingSlot;
import com.example.CarPark.repository.ParkingSlotRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ParkingSlotRepository parkingSlotRepository;

    public DataInitializer(ParkingSlotRepository parkingSlotRepository) {
        this.parkingSlotRepository = parkingSlotRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Check if parking slots already exist
        if (parkingSlotRepository.count() == 0) {
            // Create 20 parking slots (A1 to A20)
            for (int i = 1; i <= 20; i++) {
                String slotNumber = "A" + i;
                ParkingSlot slot = new ParkingSlot(slotNumber);
                parkingSlotRepository.save(slot);
            }
            System.out.println("✓ Initialized 20 parking slots (A1 to A20)");
        }
    }
}
