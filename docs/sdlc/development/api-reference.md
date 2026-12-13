# API Reference

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start endpoints -->
| Method | Path | Handler | Source | Summary |
|---|---|---|---|---|
| POST | /auth/sign-in | postAuthSignIn | `backend/src/main/java/app/auth/AuthController.java:54` | Authenticate and establish a server-side session; returns an opaque token in the body. |
| POST | /auth/sign-out | postAuthSignOut | `backend/src/main/java/app/api/ApiController.java:54` | Revoke the current session token on the server. |
| POST | /auth/sign-up | postAuthSignUp | `backend/src/main/java/app/auth/AuthController.java:36` | Create an account with email and password; rejects a duplicate email and blank fields. |
| DELETE | /books/{bookId} | deleteBooksByBookid | `backend/src/main/java/app/api/ApiController.java:184` | Permanently delete an owned book. |
| PATCH | /books/{bookId} | patchBooksByBookid | `backend/src/main/java/app/api/ApiController.java:177` | Edit an owned book's title and/or author (both remain required) and/or toggle read status. |
| GET | /health | health | `backend/src/main/java/app/HealthController.java:11` | — |
| GET | /me | getMe | `backend/src/main/java/app/api/ApiController.java:68` | Return the signed-in user's identity to confirm the session is valid. |
| GET | /shelves | getShelves | `backend/src/main/java/app/api/ApiController.java:80` | List the signed-in user's own shelves. |
| POST | /shelves | postShelves | `backend/src/main/java/app/api/ApiController.java:103` | Create a shelf; enforces 100-char limit and per-user name uniqueness. |
| DELETE | /shelves/{shelfId} | deleteShelvesByShelfid | `backend/src/main/java/app/api/ApiController.java:142` | Delete an owned shelf and cascade-delete its books. |
| PATCH | /shelves/{shelfId} | patchShelvesByShelfid | `backend/src/main/java/app/api/ApiController.java:130` | Rename an owned shelf under the same length and uniqueness rules. |
| GET | /shelves/{shelfId}/books | getShelvesByShelfidBooks | `backend/src/main/java/app/api/ApiController.java:155` | List books on an owned shelf newest-first with title, author and read status. |
| POST | /shelves/{shelfId}/books | postShelvesByShelfidBooks | `backend/src/main/java/app/api/ApiController.java:167` | Add a book (title and author required) as not-read; enforces the per-shelf limit. |
<!-- sdlc:auto:end endpoints -->

<!-- sdlc:auto:start drift -->
_Code matches the designed API._
<!-- sdlc:auto:end drift -->

<!-- sdlc:auto:start source -->
Generated from commit `5330fda`
<!-- sdlc:auto:end source -->
