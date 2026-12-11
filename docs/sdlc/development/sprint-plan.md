# Sprint Plan

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start sprints -->
## Sprint 1: Sprint 1

Deliver account access: sign-up, sign-in, sign-out, the signed-out sign-in-only gate, and session expiry with securely hashed passwords.

Capacity: 20 points · Committed: 18

| Key | Type | Title | Points | Role | Depends on |
|---|---|---|---|---|---|
| US-001 | Story | Sign up with email and password | 5 | backend-agent | — |
| US-002 | Story | Sign in to my account | 5 | backend-agent | US-001 |
| US-003 | Story | Sign-in page is the only view for a signed-out visitor | 3 | frontend-agent | US-001, US-002 |
| US-004 | Story | Sign out and end my session | 2 | backend-agent | US-002 |
| US-005 | Story | Sessions expire and passwords are protected | 3 | security-agent | US-001, US-002 |

## Sprint 2: Sprint 2

Deliver shelf management (create, view, rename, delete-with-cascade, isolation) plus the configurable per-shelf book limit and the ability to add a book.

Capacity: 20 points · Committed: 17

| Key | Type | Title | Points | Role | Depends on |
|---|---|---|---|---|---|
| US-006 | Story | Create a shelf | 3 | backend-agent | US-002 |
| US-007 | Story | View my shelves | 2 | frontend-agent | US-006 |
| US-008 | Story | Rename a shelf | 2 | backend-agent | US-006 |
| US-009 | Story | Delete a shelf and its books | 3 | backend-agent | US-006 |
| US-010 | Story | Shelf isolation between users | 2 | security-agent | US-006 |
| US-011 | Story | Add a book to a shelf | 3 | backend-agent | US-006, US-017 |
| US-017 | Story | Configure the per-shelf book limit | 2 | devops-agent | — |

## Sprint 3: Sprint 3

Deliver book management (view newest-first, toggle read status, edit, delete, isolation) and finish the responsive layout.

Capacity: 20 points · Committed: 11

| Key | Type | Title | Points | Role | Depends on |
|---|---|---|---|---|---|
| US-012 | Story | View books on a shelf newest-first | 2 | frontend-agent | US-011 |
| US-013 | Story | Toggle a book between read and not-read | 1 | backend-agent | US-011 |
| US-014 | Story | Edit a book's title and author | 2 | backend-agent | US-011 |
| US-015 | Story | Delete a book | 1 | backend-agent | US-011 |
| US-016 | Story | Book isolation between users | 2 | security-agent | US-011 |
| US-018 | Story | Responsive web application on PostgreSQL | 3 | frontend-agent | US-007, US-012 |

## Unscheduled

_Nothing unscheduled._
<!-- sdlc:auto:end sprints -->
