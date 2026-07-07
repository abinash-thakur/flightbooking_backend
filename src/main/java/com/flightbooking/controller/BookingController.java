package com.flightbooking.controller;

import com.flightbooking.dto.BookingRequest;
import com.flightbooking.dto.BookingResponse;
import com.flightbooking.model.Booking;
import com.flightbooking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/**
 * Booking endpoint. Booking is the only write operation exposed by the API.
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> book(@Valid @RequestBody BookingRequest request,
                                                UriComponentsBuilder uriBuilder) {
        Booking booking = bookingService.book(
                request.flightNumber(), request.passengerName(), request.seats());

        URI location = uriBuilder.path("/api/bookings/{id}")
                .buildAndExpand(booking.getBookingId())
                .toUri();

        return ResponseEntity.created(location).body(BookingResponse.from(booking));
    }
}
