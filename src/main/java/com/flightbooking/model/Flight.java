package com.flightbooking.model;

import com.flightbooking.exception.InsufficientSeatsException;

/**
 * A flight with a fixed seating capacity. Held in memory only.
 *
 * <p>{@code availableSeats} is mutated as bookings are made. All mutation must
 * go through {@link #reserve(int)} which is {@code synchronized} to guarantee
 * that the availability check and the decrement happen atomically, so the
 * flight can never be overbooked under concurrent requests.
 */
public class Flight {

    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final int totalSeats;
    private int availableSeats;

    public Flight(String flightNumber, String origin, String destination, int totalSeats) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
    }

    /**
     * Atomically reserves {@code seats}. The availability check, the decrement,
     * and the failure reporting all happen under the same lock, so the flight
     * can never be overbooked and the {@code available} count carried by a
     * thrown {@link InsufficientSeatsException} is always consistent with the
     * check that rejected the request (no read-outside-the-lock race).
     *
     * @throws InsufficientSeatsException if there are not enough seats
     *         (nothing is changed in that case)
     */
    public synchronized void reserve(int seats) {
        if (seats <= 0 || seats > availableSeats) {
            throw new InsufficientSeatsException(flightNumber, seats, availableSeats);
        }
        availableSeats -= seats;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public synchronized int getAvailableSeats() {
        return availableSeats;
    }
}
