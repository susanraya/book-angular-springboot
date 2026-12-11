# Planning

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
### EPIC-001 · approved · source: planning:EPIC-001

Self-service email/password sign-up, sign-in and sign-out for the bookshelf app. A signed-out visitor can reach only the sign-in page; authentication uses server-side sessions with securely hashed passwords in PostgreSQL.

Goal: deliver account access and authentication. Assumptions: responsive browser web app (not native); data in PostgreSQL; sign-up is open/self-service with no admin role, no invitations, no email verification, and no password-reset flow in v1 (no email sending means no reset link); no payments/plans/billing; email sending and file uploads out of scope.

**Related:** US-001, US-002, US-003, US-004, US-005

### EPIC-002 · approved · source: planning:EPIC-002

A signed-in user creates, renames and deletes their own shelves. Names are up to 100 characters, unique per user, and each shelf caps at MAX_BOOKS_PER_SHELF books.

Goal: deliver shelf management. Shelf name uniqueness applies only within a single user's own shelves (two different users can share a shelf name). Deleting a shelf is a permanent cascade hard delete of the shelf and its books, with no trash or undo. MAX_BOOKS_PER_SHELF is one application-wide setting (default 50), not per-user.

**Related:** US-006, US-007, US-008, US-009, US-010

### EPIC-003 · approved · source: planning:EPIC-003

A signed-in user adds, views, edits, toggles read status for, and deletes books on their own shelves. Every book requires a title and author; books list newest-first by creation time.

Goal: deliver book management. 'Newest first' orders by creation time on the shelf. No search, sort options, tags, cover images, ratings or notes beyond title/author/read-status in v1. Book deletion is a permanent hard delete with no undo. File uploads (including covers) are out of scope. Adding to an already-full shelf (MAX_BOOKS_PER_SHELF) returns a 'shelf is full' message.

**Related:** US-011, US-012, US-013, US-014, US-015, US-016

### EPIC-004 · approved · source: planning:EPIC-004

Non-functional and configuration requirements: an application-level MAX_BOOKS_PER_SHELF setting (default 50) applied uniformly to all users, delivered as a responsive browser web app on PostgreSQL.

Goal: configuration and platform constraints. Single-user personal scale with modest traffic and no stated hard deadline; no team sharing or public shelves; MAX_BOOKS_PER_SHELF applies to all users rather than per-user. No email sending, payments or file uploads in this version.

**Related:** US-017, US-018

### PLAN-SPRINT-1 · approved · source: planning:Sprint 1

Sprint 1, capacity 30 points, delivers account access: sign-up, sign-in, sign-out, the signed-out sign-in-only gate, and session expiry with securely hashed passwords.

Plan v1, approved. Goal: 'Deliver account access: sign-up, sign-in, sign-out, the signed-out sign-in-only gate, and session expiry with securely hashed passwords.' Capacity: 30 points.

**Related:** EPIC-001, US-001, US-002, US-003, US-004, US-005

### PLAN-SPRINT-2 · approved · source: planning:Sprint 2

Sprint 2, capacity 30 points, delivers shelf management (create, view, rename, delete-with-cascade, isolation) plus the configurable per-shelf book limit and the ability to add a book.

Plan v1, approved. Goal: 'Deliver shelf management (create, view, rename, delete-with-cascade, isolation) plus the configurable per-shelf book limit and the ability to add a book.' Capacity: 30 points.

**Related:** EPIC-002, US-006, US-007, US-008, US-009, US-010, US-017, US-011
<!-- sdlc:auto:end narrative -->
