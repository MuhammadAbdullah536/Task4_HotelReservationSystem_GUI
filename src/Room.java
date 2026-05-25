/**
 * Room.java
 * Represents a hotel room with categorization and availability status.
 * CodeAlpha Internship — Task 4: Hotel Reservation System
 */

public class Room {

    public enum Category { STANDARD, DELUXE, SUITE }
    public enum Status   { AVAILABLE, OCCUPIED, MAINTENANCE }

    private final int      roomNumber;
    private final Category category;
    private final int      floorNumber;
    private final int      capacity;          // max guests
    private final double   pricePerNight;
    private Status         status;
    private final String   description;

    public Room(int roomNumber, Category category, int floorNumber,
                int capacity, double pricePerNight) {
        this.roomNumber    = roomNumber;
        this.category      = category;
        this.floorNumber   = floorNumber;
        this.capacity      = capacity;
        this.pricePerNight = pricePerNight;
        this.status        = Status.AVAILABLE;
        this.description   = buildDescription();
    }

    private String buildDescription() {
        return switch (category) {
            case STANDARD -> "Comfortable room with essential amenities, TV, WiFi, and en-suite bathroom.";
            case DELUXE   -> "Spacious room with king-size bed, premium amenities, city view, and mini-bar.";
            case SUITE    -> "Luxury suite with living area, jacuzzi, butler service, and panoramic views.";
        };
    }

    // ── Getters & Setters ─────────────────────────────

    public int      getRoomNumber()   { return roomNumber; }
    public Category getCategory()     { return category; }
    public int      getFloorNumber()  { return floorNumber; }
    public int      getCapacity()     { return capacity; }
    public double   getPricePerNight(){ return pricePerNight; }
    public Status   getStatus()       { return status; }
    public String   getDescription()  { return description; }
    public boolean  isAvailable()     { return status == Status.AVAILABLE; }

    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Room %-4d | Floor %d | %-8s | Capacity: %d | $%.2f/night | %-12s",
                roomNumber, floorNumber, category, capacity, pricePerNight, status);
    }
}
