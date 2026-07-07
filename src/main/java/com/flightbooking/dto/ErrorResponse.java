package com.flightbooking.dto;

import java.time.Instant;

/**
 * Structured error body returned for all handled error responses.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message
) {
}
