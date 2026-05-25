# Voice Notes API

Backend for the Voice Notes project, built with Spring Boot 3.5.

## Features
- JWT Authentication with Refresh Token rotation.
- STOMP over SockJS for real-time audio streaming.
- Google Cloud Speech-to-Text integration.
- PostgreSQL persistence with Liquibase migrations.
- Rate limiting and hardening.

## Setup
1. Configure environment: `JWT_SECRET` must be set.
2. Run with Maven: `./mvnw spring-boot:run`
3. Access Swagger UI: `http://localhost:8080/swagger-ui.html`

## Commands
- `./mvnw verify`: Run tests and check coverage
- `./mvnw spring-boot:run`: Run the application
