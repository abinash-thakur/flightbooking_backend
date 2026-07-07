package com.flightbooking.dto;

import com.flightbooking.model.Flight;

/**
 * Response body describing a flight and its remaining capacity.
 */
public record FlightResponse(
        String flightNumber,
        String origin,
        String destination,
        int totalSeats,
        int availableSeats
) {
    public static FlightResponse from(Flight flight) {
        return new FlightResponse(
                flight.getFlightNumber(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getTotalSeats(),
                flight.getAvailableSeats());
    }
}
