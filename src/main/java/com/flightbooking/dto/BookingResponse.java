package com.flightbooking.dto;

import com.flightbooking.model.Booking;

import java.time.Instant;
import java.util.UUID;

/**
 * Response body returned after a successful booking.
 */
public record BookingResponse(
        UUID bookingId,
        String flightNumber,
        String passengerName,
        int seats,
        Instant createdAt
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getBookingId(),
                booking.getFlightNumber(),
                booking.getPassengerName(),
                booking.getSeats(),
                booking.getCreatedAt());
    }
}
