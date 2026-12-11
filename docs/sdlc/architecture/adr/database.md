<!-- sdlc:auto:start adr -->
# ADR-0003: Use PostgreSQL 16 for Database

Status: Accepted  
Date: 2026-12-11

## Context and Problem Statement

Which Database technology does the project use? Decided in architecture v1.

## Considered Options

- PostgreSQL 16
- MySQL
- SQLite

## Decision Outcome

Chosen option: PostgreSQL 16, because Approved stack. A unique (user_id, name) index backs 'name is taken', an ON DELETE CASCADE foreign key removes a shelf's books, and a created_at timestamp gives a reliable newest-first sort. No search or vector features are needed, so PostgreSQL alone covers all storage.

## Consequences

A single managed instance is a scaling ceiling, but it comfortably fits a single personal user with backups for durability.
<!-- sdlc:auto:end adr -->