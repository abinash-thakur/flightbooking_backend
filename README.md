# Flight Ticket Booking API

A small REST API for booking seats on flights, built with **Spring Boot 3.5** and **Java 21**.
Storage is in-memory only; the single write operation exposed is **booking**, and the
service **never allows a flight to be overbooked**, even under concurrent requests.

## Scope & assumptions

Per the take-home brief, reasonable business requirements were chosen within the time box:

- No authentication, authorization, or rate limiting.
- No flight search or destination logic — clients already know the flight number.
- In-memory storage only (a single application instance; data is lost on restart).
- Overbooking is prevented.
- No API to retrieve bookings — only to create them.
- A few flights are **seeded at startup** so there is something to book against. A thin
  `POST /api/flights` / `GET /api/flights/{flightNumber}` surface is included purely to make
  the booking flow easy to set up and demo (the GET only reports remaining capacity).

Seeded flights:

| Flight | Route     | Seats |
|--------|-----------|-------|
| AI101  | DEL → BLR | 3     |
| AI202  | BOM → DEL | 120   |
| AI303  | BLR → HYD | 60    |

## How to run

Requires a JDK 21+ (JDK 25 works). No local Maven needed — the Maven wrapper is bundled.

```bash
# run the service (starts on http://localhost:8080)
./mvnw spring-boot:run

# run the tests
./mvnw test
```

## API

### `POST /api/bookings` — book seats

Request:

```json
{ "flightNumber": "AI101", "passengerName": "Abinash", "seats": 2 }
```

| Status | When |
|--------|------|
| `201 Created` | Booking succeeded (response body + `Location` header) |
| `400 Bad Request` | Validation failed (blank passenger, `seats < 1`, …) |
| `404 Not Found` | Unknown flight number |
| `409 Conflict` | Not enough seats available (overbooking prevented) |

### `POST /api/flights` — create a flight (demo helper)

```json
{ "flightNumber": "AI404", "origin": "DEL", "destination": "GOA", "totalSeats": 50 }
```

Returns `201 Created`, or `409 Conflict` if the flight number already exists.

### `GET /api/flights/{flightNumber}` — inspect remaining capacity (demo helper)

Returns `200 OK` with the flight and its `availableSeats`, or `404 Not Found`.

## Example requests

```bash
# Book 2 of AI101's 3 seats -> 201
curl -i -X POST localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"AI101","passengerName":"Abinash","seats":2}'

# Try to book 2 more (only 1 left) -> 409 Conflict
curl -i -X POST localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"AI101","passengerName":"Bob","seats":2}'

# Unknown flight -> 404
curl -i -X POST localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"ZZ999","passengerName":"Bob","seats":1}'

# Invalid body -> 400
curl -i -X POST localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"flightNumber":"AI101","passengerName":"","seats":0}'

# Remaining capacity on AI101 -> 200
curl localhost:8080/api/flights/AI101
```

## How overbooking is prevented

The availability check and the seat decrement happen **atomically** inside
`Flight.reserve(int)`, which is `synchronized` on the flight instance. Two concurrent
bookings on the same flight are therefore serialized, so the seat count can never be
oversold or driven negative. This is exercised by `OverbookingConcurrencyTest`, which
fires 500 parallel single-seat bookings at a 50-seat flight and asserts exactly 50 succeed.

## Project structure

```
model/       Flight, Booking (domain, in-memory)
repository/  ConcurrentHashMap-backed FlightRepository, BookingRepository
service/     BookingService (overbooking-safe booking use case)
controller/  BookingController, FlightController
dto/         request/response records + ErrorResponse
exception/   typed exceptions + GlobalExceptionHandler (@RestControllerAdvice)
config/      DataSeeder (seeds flights at startup)
```

## What I'd improve with more time

- **Persistence**: swap the in-memory maps for a database (JPA + optimistic locking / a
  `SELECT ... FOR UPDATE` or an atomic `UPDATE ... WHERE available_seats >= :n`) so state
  survives restarts and the no-overbooking invariant holds across multiple instances.
- **Booking lifecycle**: cancellation (releasing seats), a `GET /api/bookings/{id}`, and an
  **idempotency key** so a retried request doesn't double-book.
- **Richer domain**: per-seat selection / seat maps, fare classes, passenger details,
  partial-group booking rules.
- **API polish**: pagination/listing, OpenAPI/Swagger docs, and RFC 7807 `problem+json`
  error bodies.
- **Observability & hardening**: structured logging, metrics/actuator, request tracing.
```
