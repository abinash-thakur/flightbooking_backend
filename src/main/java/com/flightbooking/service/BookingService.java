package com.flightbooking.service;

import com.flightbooking.exception.FlightNotFoundException;
import com.flightbooking.exception.InsufficientSeatsException;
import com.flightbooking.model.Booking;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.BookingRepository;
import com.flightbooking.repository.FlightRepository;
import org.springframework.stereotype.Service;

/**
 * Booking use case. Overbooking is prevented by {@link Flight#reserve(int)},
 * which performs the availability check and the seat decrement atomically.
 */
@Service
public class BookingService {

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;

    public BookingService(FlightRepository flightRepository, BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
    }

    /**
     * Books {@code seats} on the given flight.
     *
     * @throws FlightNotFoundException     if the flight number is unknown
     * @throws InsufficientSeatsException  if the flight cannot fit the request
     */
    public Booking book(String flightNumber, String passengerName, int seats) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new FlightNotFoundException(flightNumber));

        if (!flight.reserve(seats)) {
            throw new InsufficientSeatsException(flightNumber, seats, flight.getAvailableSeats());
        }

        Booking booking = new Booking(flightNumber, passengerName, seats);
        return bookingRepository.save(booking);
    }
}
