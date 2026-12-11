# GrandStay – Hotel Booking Website

A hotel booking web application built with **Java 17** and **Spring Boot 3**.
Guests can browse rooms, search by date, and book a stay. The same business logic is exposed through a REST API.

## Features
- Search rooms by check-in / check-out dates (only free rooms are returned)
- Booking with server-side validation and **double-booking prevention** (overlap check)
- Automatic price calculation (nights x rate)
- Server-rendered UI with Thymeleaf and responsive CSS
- REST API with RFC 7807 error responses (`ProblemDetail`)
- Booking cancellation via API
- Unit tests with JUnit 5 and Mockito

## Tech Stack
Java 17 · Spring Boot 3.3 · Spring Web · Spring Data JPA · Thymeleaf · Bean Validation · H2 · Maven

## Architecture
```
controller  ->  service  ->  repository  ->  database
   |              |
  dto         exception
```
| Package      | Responsibility                                   |
|--------------|--------------------------------------------------|
| `controller` | Thymeleaf pages (`WebController`) and `api/` REST |
| `service`    | Business rules (availability, pricing)           |
| `repository` | Spring Data JPA queries                          |
| `model`      | JPA entities and enums                           |
| `dto`        | Request / response objects                       |
| `exception`  | Domain exceptions and REST error mapping         |
| `config`     | Demo data seeding                                |

## Run locally
Requires JDK 17+ and Maven (or use VS Code's Spring Boot Dashboard).

```bash
mvn spring-boot:run
```
Open http://localhost:8080 · H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:grandstay`)

Run tests: `mvn test`

## REST API
| Method | Endpoint                         | Description                         |
|--------|----------------------------------|-------------------------------------|
| GET    | `/api/rooms?checkIn=&checkOut=`  | List rooms (available for dates)    |
| GET    | `/api/rooms/{id}`                | Room details                        |
| POST   | `/api/rooms/{id}/bookings`       | Create a booking                    |
| GET    | `/api/bookings/{id}`             | Get a booking                       |
| DELETE | `/api/bookings/{id}`             | Cancel a booking                    |

Example:
```bash
curl -X POST http://localhost:8080/api/rooms/3/bookings \
  -H "Content-Type: application/json" \
  -d '{"guestName":"Asha","guestEmail":"asha@example.com","checkIn":"2027-01-10","checkOut":"2027-01-12"}'
```

## Possible improvements
Spring Security login, PostgreSQL + Flyway, payment integration, Docker, GitHub Actions CI.
