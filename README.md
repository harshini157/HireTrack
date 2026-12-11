# HireTrack — Interview Scheduling System

A starter full-stack project using Java 17, Spring Boot, Spring Data JPA, MySQL, HTML, CSS, Bootstrap and JavaScript.

## Features
- Add, list, search, edit and delete candidates
- Add, list, edit and delete interviewers
- Schedule interviews and prevent overlapping time slots for the same candidate or interviewer
- Mark interviews Scheduled, Completed or Cancelled
- Dashboard counts and upcoming interviews

## Run it
1. Install JDK 17+, Maven 3.8+ and MySQL 8+.
2. Run in MySQL: `CREATE DATABASE hiretrack;`
3. Open `src/main/resources/application.properties` and set the MySQL username/password, or use `DB_USERNAME` and `DB_PASSWORD` environment variables.
4. From the project root run: `mvn spring-boot:run`
5. Open `http://localhost:8080`.

Spring Boot automatically creates/updates tables with JPA. Add candidates and interviewers before scheduling interviews.

## Conflict logic
Overlapping slots satisfy `existingStart < requestedEnd && existingEnd > requestedStart`. Back-to-back bookings are allowed; cancelled interviews do not block slots.

## API
- `GET/POST /api/candidates`
- `PUT/DELETE /api/candidates/{id}`
- `GET/POST /api/interviewers`
- `PUT/DELETE /api/interviewers/{id}`
- `GET/POST /api/interviews`
- `PATCH /api/interviews/{id}/status`
- `GET /api/dashboard`

## Future enhancements
Authentication/roles, email notifications, feedback and ratings, calendar views, rescheduling history, automated interviewer assignment and automated tests.

## Important
This is an educational MVP, not production-ready. Add Spring Security, authorization, stronger validation, tests and safe handling of simultaneous booking requests before public deployment.
