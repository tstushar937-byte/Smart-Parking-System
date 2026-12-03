
package smartparking.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartparking.entity.Booking;
import smartparking.entity.ParkingSlot;
import smartparking.repository.BookingRepository;
import smartparking.repository.ParkingSlotRepository;

@Service
public class ParkingStatusScheduler {

    private static final ZoneId IST =
            ZoneId.of("Asia/Kolkata");

    private final BookingRepository bookingRepository;
    private final ParkingSlotRepository parkingSlotRepository;

    public ParkingStatusScheduler(
            BookingRepository bookingRepository,
            ParkingSlotRepository parkingSlotRepository) {

        this.bookingRepository = bookingRepository;
        this.parkingSlotRepository = parkingSlotRepository;
    }

    // Check parking bookings every 10 seconds
    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void updateParkingStatus() {

        LocalDateTime now = LocalDateTime.now(IST);

        List<Booking> activeBookings =
                bookingRepository.findActiveBookings(now);

        List<Booking> expiredBookings =
                bookingRepository.findExpiredBookings(now);

        Set<Long> activeSlotIds = activeBookings.stream()
                .map(booking -> booking.getParkingSlot().getId())
                .collect(Collectors.toSet());

        // Occupy slots for active bookings
        for (Booking booking : activeBookings) {

            ParkingSlot slot = booking.getParkingSlot();

            if (!slot.isManuallyOccupied() &&
                    "AVAILABLE".equalsIgnoreCase(slot.getStatus())) {

                slot.setStatus("OCCUPIED");
                parkingSlotRepository.save(slot);

                System.out.println(
                        "Slot automatically occupied: " + slot.getId());
            }
        }

        // Complete expired bookings
        for (Booking booking : expiredBookings) {

            ParkingSlot slot = booking.getParkingSlot();

            booking.setStatus("COMPLETED");
            bookingRepository.save(booking);

            // Release only when:
            // 1. No other active booking exists
            // 2. Slot is not manually occupied
            // 3. Slot is currently occupied

            if (!activeSlotIds.contains(slot.getId()) &&
                    !slot.isManuallyOccupied() &&
                    "OCCUPIED".equalsIgnoreCase(slot.getStatus())) {

                slot.setStatus("AVAILABLE");
                parkingSlotRepository.save(slot);

                System.out.println(
                        "Slot automatically released: " + slot.getId());
            }
        }
    }
}
