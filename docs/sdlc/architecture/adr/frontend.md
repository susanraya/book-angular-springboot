<!-- sdlc:auto:start adr -->
# ADR-0001: Use Angular 22 for Frontend

Status: Accepted  
Date: 2026-12-11

## Context and Problem Statement

Which Frontend technology does the project use? Decided in architecture v1.

## Considered Options

- Angular 22
- React
- Vue

## Decision Outcome

Chosen option: Angular 22, because Approved stack. Angular 22's router guards enforce that a signed-out visitor only reaches sign-in/sign-up, its HttpClient attaches the Authorization bearer header via an interceptor, and reactive forms cover required-field and length validation. Layout uses CSS flex/grid for responsive sign-in, shelves and books views.

## Consequences

Angular carries more framework weight than a minimal SPA, but its batteries-included routing, forms and HTTP tooling fit this CRUD app with no extra UI libraries.
<!-- sdlc:auto:end adr -->