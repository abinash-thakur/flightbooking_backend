package com.flightbooking.repository;

import com.flightbooking.model.Booking;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store of confirmed bookings keyed by booking id.
 */
@Repository
public class BookingRepository {

    private final ConcurrentHashMap<UUID, Booking> bookings = new ConcurrentHashMap<>();

    public Booking save(Booking booking) {
        bookings.put(booking.getBookingId(), booking);
        return booking;
    }

    public int count() {
        return bookings.size();
    }
}
