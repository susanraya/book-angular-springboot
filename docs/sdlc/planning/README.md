# Planning

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
### EPIC-001 · approved · source: planning:EPIC-001

Self-service email/password sign-up, sign-in and sign-out for the app, with a signed-out visitor limited to the sign-in page.

Authentication uses server-side sessions with securely hashed passwords stored in PostgreSQL. Assumptions: delivered as a responsive browser web app, not native; data stored in PostgreSQL; open self-service sign-up with no admin role, invitations, email verification or password-reset flow in v1; no payments/billing; email sending and file uploads out of scope.

**Related:** US-001, US-002, US-003, US-004, US-005

### EPIC-002 · approved · source: planning:EPIC-002

A signed-in user creates, renames and deletes their own shelves, each limited to MAX_BOOKS_PER_SHELF books.

Shelf names are up to 100 characters and unique per user; a duplicate returns 'name is taken'. Deleting a shelf cascades to delete every book on it (hard delete, no trash/undo). MAX_BOOKS_PER_SHELF is an application-level setting, default 50, applied to all users. Assumptions: uniqueness is scoped per-user only; shelf deletion is permanent; the book limit is application-wide, not per-user.

**Related:** US-006, US-007, US-008, US-009, US-010

### EPIC-003 · approved · source: planning:EPIC-003

A signed-in user adds, views, edits, toggles read status for, and deletes books on their own shelves.

A book requires title and author, both required on edit too. Books are listed newest-first by creation time, showing title, author and read status. Deleting a book is a permanent hard delete. Adding to a shelf already at MAX_BOOKS_PER_SHELF returns 'shelf is full'. Assumptions: 'newest first' is ordered by creation time; no search, sorting options, tags, cover images, ratings or notes in v1; book deletion is permanent; file uploads (including covers) are out of scope.

**Related:** US-011, US-012, US-013, US-014, US-015, US-016

### EPIC-004 · approved · source: planning:EPIC-004

Non-functional and configuration requirements: a configurable per-shelf book limit and a responsive, PostgreSQL-backed web app.

MAX_BOOKS_PER_SHELF is an application-level configuration setting, default 50, applied uniformly to all users. The product is delivered as a responsive browser web app backed by PostgreSQL. No email sending, payments or file uploads are part of this version. Assumptions: single-user personal scale with modest traffic and no stated hard deadline; no team sharing or public shelves; the book limit applies to all users rather than per-user.

**Related:** US-017, US-018
<!-- sdlc:auto:end narrative -->
