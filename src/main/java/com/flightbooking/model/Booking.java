package com.flightbooking.model;

import java.time.Instant;
import java.util.UUID;

/**
 * A confirmed booking of one or more seats on a flight. Immutable.
 */
public class Booking {

    private final UUID bookingId;
    private final String flightNumber;
    private final String passengerName;
    private final int seats;
    private final Instant createdAt;

    public Booking(String flightNumber, String passengerName, int seats) {
        this.bookingId = UUID.randomUUID();
        this.flightNumber = flightNumber;
        this.passengerName = passengerName;
        this.seats = seats;
        this.createdAt = Instant.now();
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public int getSeats() {
        return seats;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
