<!-- sdlc:auto:start adr -->
# ADR-0002: Use Spring Boot 4.1 for Backend

Status: Accepted  
Date: 2026-12-11

## Context and Problem Statement

Which Backend technology does the project use? Decided in architecture v1.

## Considered Options

- Spring Boot 4.1
- Node/Express
- FastAPI

## Decision Outcome

Chosen option: Spring Boot 4.1, because Approved stack. Spring MVC exposes the REST endpoints, Spring Data JPA maps users/sessions/shelves/books, Bean Validation enforces required fields and the 100-char name, and MAX_BOOKS_PER_SHELF is read from application configuration. BCrypt from Spring Security Crypto hashes passwords.

## Consequences

JVM cold starts are slower than a lightweight runtime, acceptable for a personal app on App Runner where an instance stays warm under modest traffic.
<!-- sdlc:auto:end adr -->