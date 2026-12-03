
package smartparking.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartparking.entity.ParkingSlot;
import smartparking.repository.BookingRepository;
import smartparking.repository.ParkingSlotRepository;

@Service
public class ParkingSlotService {

    private static final ZoneId IST =
            ZoneId.of("Asia/Kolkata");

    private final ParkingSlotRepository parkingSlotRepository;
    private final BookingRepository bookingRepository;

    public ParkingSlotService(
            ParkingSlotRepository parkingSlotRepository,
            BookingRepository bookingRepository) {

        this.parkingSlotRepository = parkingSlotRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<ParkingSlot> getAllSlots() {
        return parkingSlotRepository.findAll();
    }

    public List<ParkingSlot> getSlotsByFloor(int floor) {
        return parkingSlotRepository.findByFloor(floor);
    }

    public List<ParkingSlot> getSlotsByVehicleType(String vehicleType) {
        return parkingSlotRepository.findByVehicleType(vehicleType);
    }

    // Update parking slot status manually by admin
    @Transactional
    public ParkingSlot updateSlotStatus(Long id, String status) {

        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Parking slot not found"));

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }

        String newStatus = status.trim().toUpperCase(Locale.ROOT);

        // Validate parking slot status
        if (!newStatus.equals("AVAILABLE") &&
                !newStatus.equals("OCCUPIED") &&
                !newStatus.equals("UNDER_CONSTRUCTION")) {

            throw new IllegalArgumentException(
                    "Invalid parking slot status");
        }

        LocalDateTime now = LocalDateTime.now(IST);

        // Check whether the slot has an active booking
        boolean hasActiveBooking =
                bookingRepository.findActiveBookings(now)
                        .stream()
                        .anyMatch(booking ->
                                booking.getParkingSlot()
                                        .getId()
                                        .equals(id));

        // Prevent interference with active customer bookings
        if (hasActiveBooking) {
            throw new RuntimeException(
                    "Cannot change the status of a slot with an active booking");
        }

        // Track manual occupancy
        slot.setManuallyOccupied(
                "OCCUPIED".equals(newStatus)
        );

        slot.setStatus(newStatus);

        return parkingSlotRepository.save(slot);
    }
}
