package com.flightbooking.exception;

/**
 * Thrown when a booking cannot be fulfilled because the flight does not have
 * enough available seats. Mapped to HTTP 409 Conflict.
 */
public class InsufficientSeatsException extends RuntimeException {

    public InsufficientSeatsException(String flightNumber, int requested, int available) {
        super("Not enough seats on flight " + flightNumber
                + ": requested " + requested + ", available " + available);
    }
}
