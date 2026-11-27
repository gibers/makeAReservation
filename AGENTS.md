# Project guidance

- This is a Spring Boot application that uses Playwright to automate the reservation flow and exposes an HTTP endpoint for placing a reservation.
- To test a reservation, invoke the HTTP request in `.idea/httpRequests/scratch_makeAReservation.http` (currently `GET /browser/book` on `localhost:8081`, line 3).
- When adding application logs, use Lombok's `@Slf4j` annotation on the relevant class and log through the generated `log` field.
- Write log messages in English.
