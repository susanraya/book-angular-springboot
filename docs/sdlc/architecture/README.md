# Architecture

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
## Overview

### ARCH-COMP-SPA · approved · source: architecture:components:spa

The Bookshelf Web App is a responsive Angular 22 single-page app covering sign-in/sign-up, shelves, and books views.

Responsive Angular SPA with sign-in/sign-up, shelves and books views. Stores the opaque session token and sends it as Authorization: Bearer on every API call. Route guards redirect signed-out visitors to the sign-in page.

**Related:** ARCH-COMP-API, ARCH-DEPLOY-SPA, ARCH-TECH-FRONTEND

### ARCH-COMP-API · approved · source: architecture:components:api

The Bookshelf API is a Spring Boot 4.1 REST service that handles authentication/session management and ownership-scoped CRUD for shelves and books.

Spring Boot REST API handling authentication, session issuance/expiry, and ownership-scoped CRUD for shelves and books. Enforces unique shelf name per user, per-shelf book limit (MAX_BOOKS_PER_SHELF), and cascade delete from shelf to books.

**Related:** ARCH-COMP-SPA, ARCH-COMP-DB, ARCH-DEPLOY-API, ARCH-TECH-BACKEND

### ARCH-COMP-DB · approved · source: architecture:components:db

PostgreSQL 16 provides durable storage for users, sessions, shelves and books, with constraints enforcing uniqueness and cascade deletion.

Durable storage for users, sessions, shelves and books. A unique (user_id, name) constraint on shelves enforces per-user shelf-name uniqueness. ON DELETE CASCADE from shelf to books removes a shelf's books automatically. Managed with automated backups.

**Related:** ARCH-COMP-API, ARCH-DEPLOY-DB, ARCH-TECH-DB

### ARCH-PATH-SIGNIN · approved · source: architecture:critical_paths:sign-in

Sign-in verifies the BCrypt password hash, issues an opaque session token with expiry, and returns it in the response body for the SPA to store and reuse as a bearer token.

User submits email and password. API verifies the BCrypt hash, creates a session row with an opaque token and expiry, and returns the token in the response body. The SPA stores it and sends it as a bearer token thereafter. On a mismatch, a single generic message is returned (no distinction between unknown email and wrong password).

**Related:** ARCH-COMP-API, ARCH-COMP-SPA, ARCH-ENTITY-USERS, ARCH-ENTITY-SESSIONS, ARCH-ENDPOINT-AUTH

### ARCH-PATH-ADDBOOK · approved · source: architecture:critical_paths:add-book

Adding a book resolves the session to a user, checks shelf ownership, enforces the per-shelf book limit, validates required fields, and inserts the book as unread.

An authenticated request to add a book resolves the session to a user, confirms the shelf is owned by that user (else 'not found'), counts current books against MAX_BOOKS_PER_SHELF, validates title and author, and inserts the book as not-read with a creation timestamp.

**Related:** ARCH-COMP-API, ARCH-ENTITY-BOOKS, ARCH-ENTITY-SHELVES, ARCH-ENDPOINT-BOOKS

### ARCH-PATH-DELETESHELF · approved · source: architecture:critical_paths:delete-shelf

Deleting a shelf is owner-verified then performed as a single transaction, with the database cascading deletion to all of that shelf's books.

Owner deletes a shelf after confirmation. The API verifies ownership and deletes the shelf, with the database cascading deletion to all its books in a single transaction.

**Related:** ARCH-COMP-API, ARCH-COMP-DB, ARCH-ENTITY-SHELVES, ARCH-ENTITY-BOOKS, ARCH-ENDPOINT-SHELVES

### ARCH-ENTITY-USERS · approved · source: architecture:entities:users

The users table stores each account's email, BCrypt password hash, and creation time.

Fields: id, email, password_hash, created_at. Password is stored only as a BCrypt hash, never in plaintext.

**Related:** ARCH-PATH-SIGNIN, ARCH-COMP-DB

### ARCH-ENTITY-SESSIONS · approved · source: architecture:entities:sessions

The sessions table backs server-side session management with an opaque token and expiry per user.

Fields: id, token, user_id, created_at, expires_at. Supports issuance, validation, expiry, and revocation (sign-out) of the opaque bearer token used across origins instead of a browser cookie.

**Related:** ARCH-PATH-SIGNIN, ARCH-COMP-DB

### ARCH-ENTITY-SHELVES · approved · source: architecture:entities:shelves

The shelves table stores each user's shelves, with a unique (user_id, name) constraint enforcing per-user name uniqueness.

Fields: id, user_id, name, created_at. A unique (user_id, name) index backs the 'name is taken' behavior. Name is limited to 100 characters at the application/validation layer.

**Related:** ARCH-PATH-DELETESHELF, ARCH-PATH-ADDBOOK, ARCH-COMP-DB

### ARCH-ENTITY-BOOKS · approved · source: architecture:entities:books

The books table stores each shelf's books with title, author, read status, and creation time, and cascades on shelf deletion.

Fields: id, shelf_id, title, author, is_read, created_at. ON DELETE CASCADE foreign key to shelves removes books automatically when their shelf is deleted. created_at supports newest-first ordering.

**Related:** ARCH-PATH-ADDBOOK, ARCH-PATH-DELETESHELF, ARCH-COMP-DB

### ARCH-ENDPOINT-AUTH · approved · source: architecture:endpoints:auth

Authentication endpoints cover sign-up, sign-in, sign-out, and session identity check.

POST /auth/sign-up - creates an account with email and password; rejects a duplicate email and blank fields. POST /auth/sign-in - authenticates and establishes a server-side session; returns an opaque token in the body. POST /auth/sign-out - revokes the current session token on the server. GET /me - returns the signed-in user's identity to confirm the session is valid.

**Related:** ARCH-PATH-SIGNIN, ARCH-ENTITY-USERS, ARCH-ENTITY-SESSIONS, ARCH-COMP-API

### ARCH-ENDPOINT-SHELVES · approved · source: architecture:endpoints:shelves

Shelf endpoints cover listing, creating, renaming, and deleting a user's own shelves.

GET /shelves - list the signed-in user's own shelves. POST /shelves - create a shelf; enforces 100-char limit and per-user name uniqueness. PATCH /shelves/{shelfId} - rename an owned shelf under the same length and uniqueness rules. DELETE /shelves/{shelfId} - delete an owned shelf and cascade-delete its books.

**Related:** ARCH-PATH-DELETESHELF, ARCH-ENTITY-SHELVES, ARCH-COMP-API

### ARCH-ENDPOINT-BOOKS · approved · source: architecture:endpoints:books

Book endpoints cover listing books on a shelf, adding a book, editing/toggling read status, and deleting a book.

GET /shelves/{shelfId}/books - list books on an owned shelf newest-first with title, author and read status. POST /shelves/{shelfId}/books - add a book (title and author required) as not-read; enforces the per-shelf limit. PATCH /books/{bookId} - edit an owned book's title and/or author (both remain required) and/or toggle read status. DELETE /books/{bookId} - permanently delete an owned book.

**Related:** ARCH-PATH-ADDBOOK, ARCH-ENTITY-BOOKS, ARCH-COMP-API

### ARCH-DEPLOY-SPA · approved · source: architecture:deployment_nodes:spa

The Angular SPA is deployed as a static build served via AWS S3 + CloudFront.

Web SPA Hosting on AWS S3 + CloudFront, serving the static Angular 22 build.

**Related:** ARCH-COMP-SPA, ARCH-TECH-CLOUD

### ARCH-DEPLOY-API · approved · source: architecture:deployment_nodes:api

The Spring Boot API runs as a containerized service on AWS App Runner.

API Service on AWS App Runner, running Spring Boot 4.1 on the JVM in a container, without server management.

**Related:** ARCH-COMP-API, ARCH-TECH-CLOUD

### ARCH-DEPLOY-DB · approved · source: architecture:deployment_nodes:db

The database runs as a managed PostgreSQL 16 instance on AWS RDS.

Database on AWS RDS for PostgreSQL 16, a managed PostgreSQL 16 instance providing automated backups and encryption at rest.

**Related:** ARCH-COMP-DB, ARCH-TECH-CLOUD

### ARCH-TECH-FRONTEND · approved · source: architecture:technology_decisions:frontend

Angular 22 was approved as the frontend stack over React and Vue.

Approved stack. Angular 22's router guards enforce that a signed-out visitor only reaches sign-in/sign-up; its HttpClient attaches the Authorization bearer header via an interceptor; reactive forms cover required-field and length validation. Layout uses CSS flex/grid for responsive sign-in, shelves and books views. Alternatives considered: React, Vue.

**Related:** ARCH-COMP-SPA

### ARCH-TECH-BACKEND · approved · source: architecture:technology_decisions:backend

Spring Boot 4.1 was approved as the backend stack over Node/Express and FastAPI.

Approved stack. Spring MVC exposes the REST endpoints; Spring Data JPA maps users/sessions/shelves/books; Bean Validation enforces required fields and the 100-char name; MAX_BOOKS_PER_SHELF is read from application configuration. BCrypt from Spring Security Crypto hashes passwords. Alternatives considered: Node/Express, FastAPI.

**Related:** ARCH-COMP-API

### ARCH-TECH-DB · approved · source: architecture:technology_decisions:database

PostgreSQL 16 was approved as the database over MySQL and SQLite.

Approved stack. A unique (user_id, name) index backs 'name is taken'; an ON DELETE CASCADE foreign key removes a shelf's books; a created_at timestamp gives a reliable newest-first sort. No search or vector features are needed, so PostgreSQL alone covers all storage. Alternatives considered: MySQL, SQLite.

**Related:** ARCH-COMP-DB, ARCH-ENTITY-SHELVES, ARCH-ENTITY-BOOKS

### ARCH-TECH-CLOUD · approved · source: architecture:technology_decisions:cloud

AWS was approved as the cloud provider over Azure and GCP.

Approved stack. S3 + CloudFront serve the SPA; App Runner runs the containerized Spring Boot API without server management; RDS for PostgreSQL 16 provides a managed database with automated backups and encryption at rest. Alternatives considered: Azure, GCP.

**Related:** ARCH-DEPLOY-SPA, ARCH-DEPLOY-API, ARCH-DEPLOY-DB
<!-- sdlc:auto:end narrative -->

<!-- sdlc:auto:start building-blocks -->
## Building Block View

| ID | Name | Technology | Responsibility | Depends on |
|---|---|---|---|---|
| spa | Bookshelf Web App | Angular 22 | Responsive Angular SPA with sign-in/sign-up, shelves and books views; stores the opaque session token and sends it as Authorization: Bearer on every API call; routes guard signed-out visitors to the sign-in page. | api |
| api | Bookshelf API | Spring Boot 4.1 | Spring Boot REST API handling authentication, session issuance/expiry, and ownership-scoped CRUD for shelves and books; enforces unique shelf name per user, per-shelf book limit, and cascade delete. | db |
| db | PostgreSQL Database | PostgreSQL 16 | Durable storage for users, sessions, shelves and books with a unique (user_id, name) constraint on shelves and ON DELETE CASCADE from shelf to books; managed with automated backups. | — |

```mermaid
graph TD
  c_spa["Bookshelf Web App"]
  c_api["Bookshelf API"]
  c_db["PostgreSQL Database"]
  c_spa --> c_api
  c_api --> c_db
```
<!-- sdlc:auto:end building-blocks -->

<!-- sdlc:auto:start runtime -->
## Runtime View

### Sign in and establish a session

User submits email and password; API verifies the BCrypt hash, creates a session row with an opaque token and expiry, and returns the token in the response body. The SPA stores it and sends it as a bearer token thereafter. On mismatch a single generic message is returned.

- **Components:** spa, api, db
- **Modules:** AuthController, AuthService, SessionService, UserRepository, SessionRepository
- **Key functions:** signIn(email, password), verifyPassword(raw, hash), createSession(userId), issueToken()

```mermaid
sequenceDiagram
  participant U as Browser SPA
  participant A as Bookshelf API
  participant D as PostgreSQL
  U->>A: POST /auth/sign-in email and password
  A->>D: SELECT user by email
  D-->>A: user row with password_hash
  A->>A: verify BCrypt hash
  A->>D: INSERT session token and expires_at
  D-->>A: session saved
  A-->>U: 200 token in body
  U->>U: store token for Authorization Bearer
```

### Add a book with limit enforcement

An authenticated request to add a book resolves the session to a user, confirms the shelf is owned by that user (else 'not found'), counts current books against MAX_BOOKS_PER_SHELF, validates title and author, and inserts the book as not-read with a creation timestamp.

- **Components:** spa, api, db
- **Modules:** BookController, SessionFilter, BookService, ShelfRepository, BookRepository
- **Key functions:** addBook(shelfId, title, author), resolveSession(token), assertOwnedShelf(shelfId, userId), countBooks(shelfId), enforceLimit(count)

```mermaid
sequenceDiagram
  participant U as Browser SPA
  participant A as Bookshelf API
  participant D as PostgreSQL
  U->>A: POST /shelves/id/books with bearer token
  A->>D: SELECT session validate not expired
  D-->>A: user id
  A->>D: SELECT shelf by id and owner
  D-->>A: shelf or none
  A->>D: COUNT books on shelf
  D-->>A: current count
  A->>A: compare count to MAX_BOOKS_PER_SHELF
  A->>D: INSERT book not-read with created_at
  D-->>A: book saved
  A-->>U: 201 created or 409 shelf is full
```

### Delete a shelf with cascade

Owner deletes a shelf after confirmation; the API verifies ownership and deletes the shelf, with the database cascading deletion to all its books in a single transaction.

- **Components:** spa, api, db
- **Modules:** ShelfController, ShelfService, ShelfRepository
- **Key functions:** deleteShelf(shelfId, userId), assertOwnedShelf(shelfId, userId)

```mermaid
sequenceDiagram
  participant U as Browser SPA
  participant A as Bookshelf API
  participant D as PostgreSQL
  U->>A: DELETE /shelves/id with bearer token
  A->>D: SELECT shelf by id and owner
  D-->>A: shelf or none
  A->>D: DELETE shelf cascade removes books
  D-->>A: rows deleted
  A-->>U: 204 no content or 404 not found
```
<!-- sdlc:auto:end runtime -->

<!-- sdlc:auto:start deployment-view -->
## Deployment View

| Name | Service | Runtime | Scaling | Environment |
|---|---|---|---|---|
| Web SPA Hosting | AWS S3 + CloudFront | Static Angular 22 build | CDN edge, serverless | dev |
| API Service | AWS App Runner | Spring Boot 4.1 on JVM (container) | 1 instance, auto-scale on request volume | dev |
| Database | AWS RDS for PostgreSQL 16 | PostgreSQL 16 managed | Single instance with automated daily backups | dev |

| Source | Target | Protocol |
|---|---|---|
| Web SPA Hosting | API Service | HTTPS |
| API Service | Database | TLS (PostgreSQL wire) |

```mermaid
graph LR
  n_Web_SPA_Hosting["Web SPA Hosting<br/>AWS S3 + CloudFront"]
  n_API_Service["API Service<br/>AWS App Runner"]
  n_Database["Database<br/>AWS RDS for PostgreSQL 16"]
  n_Web_SPA_Hosting -->|"HTTPS"| n_API_Service
  n_API_Service -->|"TLS (PostgreSQL wire)"| n_Database
```
<!-- sdlc:auto:end deployment-view -->

<!-- sdlc:auto:start decisions -->
## Architecture Decisions

| Layer | Choice | ADR |
|---|---|---|
| Frontend | Angular 22 | [ADR-0001](adr/frontend.md) |
| Backend | Spring Boot 4.1 | [ADR-0002](adr/backend.md) |
| Database | PostgreSQL 16 | [ADR-0003](adr/database.md) |
| Cloud | AWS | [ADR-0004](adr/cloud.md) |
<!-- sdlc:auto:end decisions -->

<!-- sdlc:auto:start links -->
## Related Documents

- [Data Model](data-model.md)
- [API Specification](api/openapi.yaml)
- [Architecture Decision Records](adr/README.md)
<!-- sdlc:auto:end links -->
