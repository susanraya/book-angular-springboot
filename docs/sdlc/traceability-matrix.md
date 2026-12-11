# Traceability Matrix

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start legend -->
Built from recorded links, not written by a model: requirement key → plan item (`source_stable_key`) → development ticket (`stable_key`) → the ticket's test steps → the last live deployment that started after the work finished. **AC tests** counts the story's acceptance criteria that have a test case, and those whose test cases all passed in the latest finished E2E run. **Tests** counts the tests written for the story, and **Result** how many last passed, how many failed and when, as of this page's generation; the Documentation tab shows them live.
<!-- sdlc:auto:end legend -->

<!-- sdlc:auto:start matrix -->
| Requirement | Epic | Title | Plan items | Sprint | Design | Code | Commits | Ticket | Test step | Tests | Result | AC tests | Deployed |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| US-001 | EPIC-001 | Sign up with email and password | US-001 | 1 | POST /auth/sign-up, api, db, spa, users | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
| US-002 | EPIC-001 | Sign in to my account | US-002 | 1 | POST /auth/sign-in, api, db, sessions, spa, users | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-003 | EPIC-001 | Sign-in page is the only view for a signed-out visitor | US-003 | 1 | GET /me, api, sessions, spa | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-004 | EPIC-001 | Sign out and end my session | US-004 | 1 | POST /auth/sign-out, api, sessions, spa | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-005 | EPIC-001 | Sessions expire and passwords are protected | US-005 | 1 | api, db, sessions, users | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-006 | EPIC-002 | Create a shelf | US-006 | 2 | POST /shelves, api, db, shelves, spa | — | — | not started | not run | 0 | No tests | 0/4 tested · 0/4 passing | — |
| US-007 | EPIC-002 | View my shelves | US-007 | 2 | GET /shelves, api, shelves, spa | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-008 | EPIC-002 | Rename a shelf | US-008 | 2 | PATCH /shelves/{shelfId}, api, db, shelves, spa | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
| US-009 | EPIC-002 | Delete a shelf and its books | US-009 | 2 | DELETE /shelves/{shelfId}, api, books, db, shelves, spa | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-010 | EPIC-002 | Shelf isolation between users | US-010 | 2 | DELETE /shelves/{shelfId}, GET /shelves, PATCH /shelves/{shelfId}, api, shelves | — | — | not started | not run | 0 | No tests | 0/1 tested · 0/1 passing | — |
| US-011 | EPIC-003 | Add a book to a shelf | US-011 | 2 | POST /shelves/{shelfId}/books, api, books, db, shelves, spa | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
| US-012 | EPIC-003 | View books on a shelf newest-first | US-012 | 3 | GET /shelves/{shelfId}/books, api, books, spa | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-013 | EPIC-003 | Toggle a book between read and not-read | US-013 | 3 | PATCH /books/{bookId}, api, books, db | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-014 | EPIC-003 | Edit a book's title and author | US-014 | 3 | PATCH /books/{bookId}, api, books, db, spa | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-015 | EPIC-003 | Delete a book | US-015 | 3 | DELETE /books/{bookId}, api, books, db | — | — | not started | not run | 0 | No tests | 0/1 tested · 0/1 passing | — |
| US-016 | EPIC-003 | Book isolation between users | US-016 | 3 | DELETE /books/{bookId}, GET /shelves/{shelfId}/books, PATCH /books/{bookId}, api, books | — | — | not started | not run | 0 | No tests | 0/1 tested · 0/1 passing | — |
| US-017 | EPIC-004 | Configure the per-shelf book limit | US-017 | 2 | api | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-018 | EPIC-004 | Responsive web application on PostgreSQL | US-018 | 3 | spa | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
<!-- sdlc:auto:end matrix -->
