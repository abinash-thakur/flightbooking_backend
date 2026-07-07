package com.flightbooking.controller;

import com.flightbooking.dto.FlightRequest;
import com.flightbooking.dto.FlightResponse;
import com.flightbooking.exception.FlightNotFoundException;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.FlightRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/**
 * Flight endpoints. Not required by the task (there is no search), but a thin
 * create/read surface makes the booking flow easy to set up and demo.
 */
@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightRepository flightRepository;

    public FlightController(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @PostMapping
    public ResponseEntity<FlightResponse> create(@Valid @RequestBody FlightRequest request,
                                                 UriComponentsBuilder uriBuilder) {
        if (flightRepository.exists(request.flightNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Flight already exists: " + request.flightNumber());
        }

        Flight flight = flightRepository.save(new Flight(
                request.flightNumber(), request.origin(), request.destination(), request.totalSeats()));

        URI location = uriBuilder.path("/api/flights/{flightNumber}")
                .buildAndExpand(flight.getFlightNumber())
                .toUri();

        return ResponseEntity.created(location).body(FlightResponse.from(flight));
    }

    @GetMapping("/{flightNumber}")
    public FlightResponse get(@PathVariable String flightNumber) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new FlightNotFoundException(flightNumber));
        return FlightResponse.from(flight);
    }
}
