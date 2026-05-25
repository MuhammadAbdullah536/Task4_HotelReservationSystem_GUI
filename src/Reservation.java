/**
 * Reservation.java
 * Represents a confirmed hotel room booking.
 * CodeAlpha Internship — Task 4: Hotel Reservation System
 */

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Reservation {

    public enum Status { CONFIRMED, CANCELLED, CHECKED_IN, CHECKED_OUT }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final String    bookingId;
    private final String    guestName;
    private final String    guestEmail;
    private final String    guestPhone;
    private final Room      room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int       numberOfGuests;
    private       Status    status;
    private       boolean   paymentPaid;

    public Reservation(String bookingId, String guestName, String guestEmail, String guestPhone,
                       Room room, LocalDate checkIn, LocalDate checkOut, int numberOfGuests) {
        this.bookingId      = bookingId;
        this.guestName      = guestName;
        this.guestEmail     = guestEmail;
        this.guestPhone     = guestPhone;
        this.room           = room;
        this.checkIn        = checkIn;
        this.checkOut       = checkOut;
        this.numberOfGuests = numberOfGuests;
        this.status         = Status.CONFIRMED;
        this.paymentPaid    = false;
    }

    // ── Calculations ──────────────────────────────────

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double getTotalAmount() {
        return getNights() * room.getPricePerNight();
    }

    public double getTaxAmount() {
        return getTotalAmount() * 0.10;   // 10 % tax
    }

    public double getGrandTotal() {
        return getTotalAmount() + getTaxAmount();
    }

    // ── Getters / Setters ─────────────────────────────

    public String    getBookingId()      { return bookingId; }
    public String    getGuestName()      { return guestName; }
    public String    getGuestEmail()     { return guestEmail; }
    public String    getGuestPhone()     { return guestPhone; }
    public Room      getRoom()           { return room; }
    public LocalDate getCheckIn()        { return checkIn; }
    public LocalDate getCheckOut()       { return checkOut; }
    public int       getNumberOfGuests() { return numberOfGuests; }
    public Status    getStatus()         { return status; }
    public boolean   isPaymentPaid()     { return paymentPaid; }

    public void setStatus(Status status)        { this.status = status; }
    public void setPaymentPaid(boolean paid)    { this.paymentPaid = paid; }

    /** Print a full formatted booking receipt */
    public void printReceipt() {
        System.out.println("┌──────────────────────────────────────────────────┐");
        System.out.println("│          HOTEL RESERVATION CONFIRMATION          │");
        System.out.println("├──────────────────────────────────────────────────┤");
        System.out.printf("│  Booking ID   : %-33s│%n", bookingId);
        System.out.printf("│  Guest Name   : %-33s│%n", guestName);
        System.out.printf("│  Email        : %-33s│%n", guestEmail);
        System.out.printf("│  Phone        : %-33s│%n", guestPhone);
        System.out.println("├──────────────────────────────────────────────────┤");
        System.out.printf("│  Room         : %-33s│%n", "Room " + room.getRoomNumber());
        System.out.printf("│  Category     : %-33s│%n", room.getCategory());
        System.out.printf("│  Guests       : %-33s│%n", numberOfGuests);
        System.out.printf("│  Check-In     : %-33s│%n", checkIn.format(FMT));
        System.out.printf("│  Check-Out    : %-33s│%n", checkOut.format(FMT));
        System.out.printf("│  Nights       : %-33s│%n", getNights());
        System.out.println("├──────────────────────────────────────────────────┤");
        System.out.printf("│  Price/Night  : $%-32.2f│%n", room.getPricePerNight());
        System.out.printf("│  Sub-Total    : $%-32.2f│%n", getTotalAmount());
        System.out.printf("│  Tax (10%%)    : $%-32.2f│%n", getTaxAmount());
        System.out.printf("│  GRAND TOTAL  : $%-32.2f│%n", getGrandTotal());
        System.out.println("├──────────────────────────────────────────────────┤");
        System.out.printf("│  Status       : %-33s│%n", status);
        System.out.printf("│  Payment      : %-33s│%n", paymentPaid ? "PAID ✔" : "PENDING");
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    @Override
    public String toString() {
        return String.format("%-12s %-20s Room %-4d %-8s %s → %s  $%.2f  %s",
                bookingId, guestName, room.getRoomNumber(), room.getCategory(),
                checkIn.format(FMT), checkOut.format(FMT), getGrandTotal(), status);
    }
}
