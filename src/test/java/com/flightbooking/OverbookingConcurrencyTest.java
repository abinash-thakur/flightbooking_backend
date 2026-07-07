package com.flightbooking;

import com.flightbooking.exception.InsufficientSeatsException;
import com.flightbooking.model.Flight;
import com.flightbooking.repository.FlightRepository;
import com.flightbooking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the core invariant: under heavy concurrency a flight is never
 * overbooked. Exactly the available number of single-seat bookings succeed and
 * the rest are rejected, and available seats never goes negative.
 */
@SpringBootTest
class OverbookingConcurrencyTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private FlightRepository flightRepository;

    @Test
    void neverOverbooksUnderConcurrency() throws InterruptedException {
        int capacity = 50;
        int attempts = 500;
        String flightNumber = "CONCURRENT-TEST";
        flightRepository.save(new Flight(flightNumber, "DEL", "BLR", capacity));

        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(attempts);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        for (int i = 0; i < attempts; i++) {
            final int n = i;
            pool.submit(() -> {
                try {
                    start.await();
                    bookingService.book(flightNumber, "passenger-" + n, 1);
                    success.incrementAndGet();
                } catch (InsufficientSeatsException e) {
                    rejected.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        assertThat(done.await(30, TimeUnit.SECONDS)).isTrue();
        pool.shutdownNow();

        assertThat(success.get()).isEqualTo(capacity);
        assertThat(rejected.get()).isEqualTo(attempts - capacity);
        assertThat(flightRepository.findByFlightNumber(flightNumber).orElseThrow().getAvailableSeats())
                .isZero();
    }
}
