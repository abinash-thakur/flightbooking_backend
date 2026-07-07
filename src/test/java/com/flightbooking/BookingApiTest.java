package com.flightbooking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flightbooking.dto.BookingRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end web tests for the booking flow against the seeded flights.
 * Flight AI101 is seeded with 3 seats, which makes overbooking easy to hit.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookingApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String json(String flightNumber, String passenger, int seats) throws Exception {
        return objectMapper.writeValueAsString(new BookingRequest(flightNumber, passenger, seats));
    }

    @Test
    void booksSeatsSuccessfully() throws Exception {
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("AI202", "Abinash", 2)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", notNullValue()))
                .andExpect(jsonPath("$.bookingId", notNullValue()))
                .andExpect(jsonPath("$.flightNumber").value("AI202"))
                .andExpect(jsonPath("$.seats").value(2));
    }

    @Test
    void returns404ForUnknownFlight() throws Exception {
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("ZZ999", "Abinash", 1)))
                .andExpect(status().isNotFound());
    }

    @Test
    void returns409WhenOverbooking() throws Exception {
        // AI303 has 60 seats; ask for 61.
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("AI303", "Abinash", 61)))
                .andExpect(status().isConflict());
    }

    @Test
    void returns400ForInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("AI202", "", 0)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUnknownFlightReturns404() throws Exception {
        mockMvc.perform(get("/api/flights/ZZ999"))
                .andExpect(status().isNotFound());
    }
}
