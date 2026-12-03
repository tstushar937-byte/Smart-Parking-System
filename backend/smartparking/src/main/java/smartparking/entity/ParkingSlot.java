
package smartparking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parking_slots")
public class ParkingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String slotNumber;

    private int floor;

    private String vehicleType;

    private String status;

    private double pricePerHour;

    // Distinguish manual occupancy from customer bookings
    @Column(name = "manually_occupied", nullable = false,
            columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean manuallyOccupied = false;

    public ParkingSlot() {
    }

    public ParkingSlot(String slotNumber, int floor,
                       String vehicleType, String status,
                       double pricePerHour) {

        this.slotNumber = slotNumber;
        this.floor = floor;
        this.vehicleType = vehicleType;
        this.status = status;
        this.pricePerHour = pricePerHour;
        this.manuallyOccupied = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public boolean isManuallyOccupied() {
        return manuallyOccupied;
    }

    public void setManuallyOccupied(boolean manuallyOccupied) {
        this.manuallyOccupied = manuallyOccupied;
    }
}
