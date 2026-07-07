package com.flightbooking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for creating a booking.
 */
public record BookingRequest(
        @NotBlank(message = "flightNumber is required")
        String flightNumber,

        @NotBlank(message = "passengerName is required")
        @Size(max = 100, message = "passengerName must be at most 100 characters")
        String passengerName,

        @Min(value = 1, message = "seats must be at least 1")
        @Max(value = 1000, message = "seats must be at most 1000")
        int seats
) {
}
