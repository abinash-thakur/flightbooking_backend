package com.flightbooking.config;

import com.flightbooking.model.Flight;
import com.flightbooking.repository.FlightRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds a few flights at startup so the booking API has something to book
 * against (there is no search API; clients are assumed to know the flight
 * number already).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final FlightRepository flightRepository;

    public DataSeeder(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    public void run(String... args) {
        flightRepository.save(new Flight("AI101", "DEL", "BLR", 3));
        flightRepository.save(new Flight("AI202", "BOM", "DEL", 120));
        flightRepository.save(new Flight("AI303", "BLR", "HYD", 60));
    }
}
