# Product Requirements

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
## Summary

### REQ-STACK-001 · approved · source: requirements:technology-stack

Product owner approved an exact technology stack for the frontend and backend frameworks; no substitutions permitted.

Backend: Spring Boot 4.1. Frontend: Angular 22. Approved as part of requirements v1 (status: approved).

### REQ-SVC-001 · approved · source: requirements:technology-stack

Approved managed cloud and database services: AWS for hosting, PostgreSQL 16 as the data store.

Cloud: AWS -- chosen as a reliable, low-maintenance place to run the web app and a managed PostgreSQL database with backups, suited to a private personal app with modest traffic and room to grow without managing servers directly. Database: PostgreSQL 16 -- fits the data model (shelves belong to users, books belong to shelves) with a database-enforced unique constraint on shelf name per user (backs the 'name is taken' message), cascade deletion of a shelf's books when the shelf is deleted, and creation-time tracking on books for a reliable 'newest first' sort.

### REQ-SCOPE-001 · approved · source: requirements:capabilities-in-scope

Defines what is in scope for v1 (accounts, shelves, books, settings) and explicitly out of scope (email, payments, file uploads).

In scope: email/password sign-up, sign-in, sign-out; sign-in page as the only view for signed-out visitors; shelves and books visible only to their owner (others 'not found'); create/rename/delete shelf (name up to 100 chars, per-user unique, 'name is taken' message); delete shelf cascades to its books; add book with required title and author; view a shelf's books newest-first with title, author, read status; toggle read status; edit book title/author (both remain required); delete book; 'shelf is full' message at the per-shelf limit; server-side session/cookie login with securely hashed passwords; open self-service sign-up with no email verification or password reset; MAX_BOOKS_PER_SHELF configurable setting, default 50, applied to all users; responsive browser web application for a single personal user. Out of scope: no email sending, no payments, no file uploads. All data stored in PostgreSQL. Delivery scope noted as 'lightweight', requirements version 1.

### REQ-FEAT-SIGNIN-001 · approved · source: requirements:functional:sign-in-accounts

Functional requirements for account sign-up, sign-in, and sign-out.

Sign up with email and password: a signed-out visitor creates an account with email and password; duplicate email is rejected with 'email already in use'; blank email or password shows a validation message naming the missing field. Sign in: registered user signs in with email and password and is taken to their shelves; unregistered email or wrong password shows one generic 'email or password is incorrect' message without revealing which. Reach sign-up from sign-in: the sign-in page shows a link/control to the self-service sign-up form. Sign out: a signed-in user can sign out, ending their session and returning to the sign-in page.

### REQ-FEAT-SHELVES-001 · approved · source: requirements:functional:shelves

Functional requirements for creating, viewing, renaming and deleting shelves.

Create a shelf: name up to 100 characters, owned by the creator, appears in their shelves list; empty/too-long name rejected with validation message; duplicate name (per-user) rejected with 'name is taken'. View my shelves: a signed-in user sees only their own shelves; empty state invites creating a first shelf when none exist. Rename a shelf: same 100-character and per-user-uniqueness rules as creation, with the same validation/'name is taken' messages. Delete a shelf and its books: deletion is permanent, requires confirmation, and cascades to remove all books on the shelf with no trash or undo.

### REQ-FEAT-BOOKS-001 · approved · source: requirements:functional:books

Functional requirements for adding, viewing, toggling, editing and deleting books on a shelf.

Add a book: requires title and author; added as not-read and appears at the top (newest); blank title/author rejected with validation message; adding to a shelf already at the book limit shows 'shelf is full'. View books newest-first: books ordered by creation time, newest first, each showing title, author, read status; empty state shown when a shelf has no books. Toggle read status: mark a book read or back to not-read, updates in the shelf list. Edit a book's title and author: both remain required; clearing either is rejected with a validation message. Delete a book: permanent removal with no trash or undo, no longer appears in the list.

### REQ-FEAT-SETTINGS-001 · approved · source: requirements:functional:settings-platform

Functional requirement for the configurable per-shelf book limit.

The per-shelf book limit is an application-level setting (MAX_BOOKS_PER_SHELF), default 50, applied to all users, changeable without code changes. When a shelf reaches the configured limit, adding another book shows a 'shelf is full' message.

### NFR-001 · approved · source: requirements:NFR-001

[privacy] Shelves and books are visible and changeable only by their owner.

Each user can see and change only their own shelves and books; a shelf or book belonging to another user appears as 'not found' and cannot be viewed, renamed, edited, toggled or deleted.

### NFR-002 · approved · source: requirements:NFR-002

[security] Only sign-in and sign-up pages are reachable when signed out.

A signed-out visitor requesting any application page other than sign-in or sign-up is redirected to the sign-in page, and no shelf or book data is shown.

### NFR-003 · approved · source: requirements:NFR-003

[security] Sessions expire after inactivity/lifetime, and signing out ends them immediately.

A session is treated as expired once inactive or active longer than the configured session lifetime; signing out also ends the session. After expiry or sign-out, using the back button or a saved URL redirects to sign-in and shows no shelf or book data.

### NFR-004 · approved · source: requirements:NFR-004

[security] Passwords are stored only as a secure hash.

Each account password is stored only as a secure hash and never in plain text; the plain-text password is never stored or displayed when the user record is inspected.

### NFR-005 · approved · source: requirements:NFR-005

[usability] Responsive layout across narrow and wide screens.

The sign-in, shelves and books views adapt to screen size so they remain usable on both narrow mobile screens and wide desktop screens in a browser.

### NFR-006 · approved · source: requirements:NFR-006

[availability] Shelves, books and accounts are durably stored.

Creates, changes and deletes to shelves, books and accounts are persisted so data remains available after the session ends and the user signs in again, using a managed database with backups.

### NFR-007 · approved · source: requirements:NFR-007

[security, accepted risk] No email verification or password recovery in this version.

Sign-up is open and self-service with no email verification, and there is no password-reset flow, so email ownership is not confirmed and a forgotten password cannot be recovered in this version. Explicitly accepted as a risk.
<!-- sdlc:auto:end narrative -->

<!-- sdlc:auto:start summary -->
**Requirements version:** v1  
**Delivery scope:** lightweight  
**Approved:** 2026-12-11

**Capabilities in scope:** Email and password sign-up, sign-in and sign-out, Sign-in page as the only view for a signed-out visitor, Shelves and books visible only to their owner (others appear 'not found'), Create a shelf with a name up to 100 characters, 'Name is taken' message for a duplicate shelf name, Rename a shelf under the same length and uniqueness rules, Delete a shelf, which also deletes its books, Add a book with required title and author to a shelf, View a shelf's books newest-first with title, author and read status, Toggle a book between read and not-read, Edit a book's title and author (both stay required), Delete a book, 'Shelf is full' message at the per-shelf book limit, Server-side session/cookie login with securely hashed passwords, Open self-service sign-up with no email verification or password reset, MAX_BOOKS_PER_SHELF configurable setting, default 50, applied to all users, Responsive browser web application for a single personal user

**Approved technology stack:**

| Layer | Choice | Rationale |
|---|---|---|
| backend | Spring Boot | — |
| cloud | AWS | A private personal app with modest traffic needs a reliable place to run the web app and a managed PostgreSQL database with backups — nothing exotic. AWS is the default and covers both with room to grow if more people sign up, without you managing servers yourself. |
| database | PostgreSQL | You named PostgreSQL yourself, and it fits precisely: shelves belong to users and books belong to shelves, with a database-enforced unique constraint on shelf name per user (backing your 'name is taken' message) and automatic deletion of a shelf's books when the shelf is deleted (your cascade rule). It also records each book's creation time so 'newest first' is a reliable sort. |
| frontend | Angular | — |
<!-- sdlc:auto:end summary -->

<!-- sdlc:auto:start epics -->
## EPIC-001: Account Access and Authentication

Self-service email and password sign-up, sign-in and sign-out for a personal bookshelf web application. A signed-out visitor can only reach the sign-in page. Authentication uses server-side sessions with securely hashed passwords stored in PostgreSQL.

Assumptions surfaced here: Delivered as a responsive browser web application, not a native mobile or desktop app. Data is stored in PostgreSQL. Sign-up is open and self-service to anyone with an email and password; there is no admin role, no invitations, no email verification and no password-reset flow in v1 (with no email sending there is no reset link). No payments, plans or billing of any kind. Email sending and file uploads are out of scope.

### US-001: Sign up with email and password

**Priority:** critical

> As a new visitor, I want to create an account using my email address and a password, so that I can start tracking my own shelves and books.

| ID | Given | When | Then |
|---|---|---|---|
| AC-001 | I am a signed-out visitor on the sign-up form | I submit a valid, not-yet-registered email address and a password such as <choose-a-password> | my account is created, my password is stored only as a secure hash (never in plain text), and I am signed in or directed to sign in |
| AC-002 | an account already exists for a given email address | I submit the sign-up form with that same email address | the account is not created and I see a message that the email is already in use |
| AC-003 | I am on the sign-up form | I submit with the email or password field left blank | the account is not created and I see a validation message indicating which required field is missing |

### US-002: Sign in to my account

**Priority:** critical

> As a registered user, I want to sign in with my email and password, so that I can access my shelves and books.

| ID | Given | When | Then |
|---|---|---|---|
| AC-004 | I have a registered account | I submit my correct email and password on the sign-in page | a server-side session is established and I am taken to my shelves |
| AC-005 | I am on the sign-in page | I submit an email that is not registered or an incorrect password | I am not signed in and I see a message that the email or password is incorrect, without revealing which one |

### US-003: Sign-in page is the only view for a signed-out visitor

**Priority:** high

> As a signed-out visitor, I want to be shown only the sign-in page (with a way to reach sign-up), so that no shelves or books are exposed to anyone who is not signed in.

| ID | Given | When | Then |
|---|---|---|---|
| AC-006 | I am not signed in | I request any application URL other than sign-in or sign-up | I am redirected to the sign-in page and no shelf or book data is shown |
| AC-007 | I am not signed in | I view the sign-in page | I see a link or control to reach the self-service sign-up form |

### US-004: Sign out and end my session

**Priority:** high

> As a signed-in user, I want to sign out, so that my session ends and no one using the same browser can reach my data.

| ID | Given | When | Then |
|---|---|---|---|
| AC-008 | I am signed in | I choose to sign out | my session is ended and I am returned to the sign-in page |
| AC-009 | I have signed out | I try to open a page that requires sign-in using the browser back button or a saved URL | I am redirected to the sign-in page and no shelf or book data is shown |

### US-005: Sessions expire and passwords are protected

**Priority:** high

> As a security-conscious user, I want my session to expire and my password to be stored only as a secure hash, so that my account stays protected even if my device is left unattended or the database is exposed.

| ID | Given | When | Then |
|---|---|---|---|
| AC-010 | I am signed in | my session has been inactive or valid longer than the configured session lifetime | the session is treated as expired and the next request requires me to sign in again |
| AC-011 | an account has been created | the stored user record is inspected | only a secure hash of the password is present and the plain-text password is never stored or displayed |

## EPIC-002: Shelf Management

A signed-in user creates, renames and deletes their own shelves. Shelf names are up to 100 characters and must be unique per user; a duplicate returns a 'name is taken' message. Deleting a shelf also deletes every book on it (cascade hard delete, no trash or undo). Each shelf holds at most MAX_BOOKS_PER_SHELF books, an application-level configuration setting with a default of 50 applied to all users.

Assumptions surfaced here: shelf names are unique only within a single user's own shelves; deleting a shelf is a permanent cascade delete with no undo; MAX_BOOKS_PER_SHELF is a single application-wide setting, not per-user.

### US-006: Create a shelf

**Priority:** critical

> As a signed-in user, I want to create a shelf with a name of up to 100 characters, so that I can organise my books into named groups.

| ID | Given | When | Then |
|---|---|---|---|
| AC-012 | I am signed in and have no shelf named 'To Read' | I create a shelf with the name 'To Read' (100 characters or fewer) | the shelf is created, owned by me, and appears in my list of shelves |
| AC-013 | I already own a shelf named 'To Read' | I try to create another shelf named 'To Read' | the shelf is not created and I see a 'name is taken' message |
| AC-014 | I am creating a shelf | I submit an empty name or a name longer than 100 characters | the shelf is not created and I see a validation message about the required name and 100-character limit |
| AC-015 | another user owns a shelf named 'To Read' | I create a shelf named 'To Read' | my shelf is created successfully because uniqueness applies only within my own shelves |

### US-007: View my shelves

**Priority:** high

> As a signed-in user, I want to see the list of my own shelves, so that I can choose one to work with.

| ID | Given | When | Then |
|---|---|---|---|
| AC-016 | I am signed in and own one or more shelves | I open my shelves view | I see only the shelves I own and never any shelf belonging to another user |
| AC-017 | I am signed in and own no shelves | I open my shelves view | I see an empty state inviting me to create my first shelf |

### US-008: Rename a shelf

**Priority:** medium

> As a signed-in user, I want to rename one of my shelves, so that I can correct or update its name.

| ID | Given | When | Then |
|---|---|---|---|
| AC-018 | I own a shelf and a new name of 100 characters or fewer that I do not already use | I rename the shelf to that name | the shelf's name is updated and shown in my shelves list |
| AC-019 | I own two shelves | I rename one of them to match the exact name of the other | the rename is rejected and I see a 'name is taken' message |
| AC-020 | I am renaming a shelf | I submit an empty name or a name longer than 100 characters | the rename is rejected and I see a validation message about the required name and 100-character limit |

### US-009: Delete a shelf and its books

**Priority:** medium

> As a signed-in user, I want to delete one of my shelves, so that I can remove groups of books I no longer want.

| ID | Given | When | Then |
|---|---|---|---|
| AC-021 | I own a shelf that contains books | I delete the shelf | the shelf and all books on it are permanently deleted with no trash or undo, and the shelf no longer appears in my list |
| AC-022 | I own a shelf | I am about to delete it | I am asked to confirm because the deletion is permanent and also removes the books on the shelf |

### US-010: Shelf isolation between users

**Priority:** high

> As a signed-in user, I want shelves I do not own to be inaccessible to me, so that no one can see or change another person's shelves.

| ID | Given | When | Then |
|---|---|---|---|
| AC-023 | I am signed in | I request a shelf that belongs to another user by its identifier | the shelf appears as 'not found' and I cannot view, rename or delete it |

## EPIC-003: Book Management

A signed-in user adds, views, edits, toggles read status for and deletes books on their own shelves. A book requires a title and an author, both of which remain required when edited. Books on a shelf are listed newest-first by their creation time, showing title, author and read status. Deleting a book is a permanent hard delete. Adding a book to a shelf that already holds MAX_BOOKS_PER_SHELF books returns a 'shelf is full' message.

Assumptions surfaced here: 'newest first' orders books by their creation time on the shelf; there is no search, sorting options, tags, cover images, ratings or notes beyond title, author and read status in v1; book deletion is permanent with no undo; file uploads (including cover images) are out of scope.

### US-011: Add a book to a shelf

**Priority:** critical

> As a signed-in user, I want to add a book with a title and an author to one of my shelves, so that I can track the books I own or want to read.

| ID | Given | When | Then |
|---|---|---|---|
| AC-024 | I own a shelf that holds fewer than MAX_BOOKS_PER_SHELF books | I add a book with a non-empty title and non-empty author | the book is added to that shelf as not-read and appears at the top of the shelf's list as the newest book |
| AC-025 | I am adding a book | I submit with the title or author left blank | the book is not added and I see a validation message that both title and author are required |
| AC-026 | I own a shelf that already holds MAX_BOOKS_PER_SHELF books (default 50) | I try to add another book to it | the book is not added and I see a 'shelf is full' message |

### US-012: View books on a shelf newest-first

**Priority:** high

> As a signed-in user, I want to see the books on one of my shelves newest-first with title, author and read status, so that I can review what is on the shelf with the most recent additions on top.

| ID | Given | When | Then |
|---|---|---|---|
| AC-027 | I own a shelf with several books added at different times | I open that shelf | the books are listed ordered by their creation time with the newest first, each showing its title, author and read status |
| AC-028 | I own a shelf with no books | I open that shelf | I see an empty state indicating there are no books yet |

### US-013: Toggle a book between read and not-read

**Priority:** high

> As a signed-in user, I want to mark a book as read or back to not-read, so that I can keep track of what I have finished.

| ID | Given | When | Then |
|---|---|---|---|
| AC-029 | I own a book currently marked not-read | I toggle its read status | it is marked read and its read status updates in the shelf list |
| AC-030 | I own a book currently marked read | I toggle its read status | it is marked not-read and its read status updates in the shelf list |

### US-014: Edit a book's title and author

**Priority:** medium

> As a signed-in user, I want to edit the title and author of a book I added, so that I can correct mistakes or complete the details.

| ID | Given | When | Then |
|---|---|---|---|
| AC-031 | I own a book | I change its title and/or author to non-empty values and save | the book's title and author are updated and shown in the shelf list |
| AC-032 | I am editing a book | I clear the title or the author and try to save | the change is rejected and I see a validation message that both title and author are required |

### US-015: Delete a book

**Priority:** medium

> As a signed-in user, I want to delete a book from my shelf, so that I can remove books I no longer want to track.

| ID | Given | When | Then |
|---|---|---|---|
| AC-033 | I own a book on one of my shelves | I delete the book | it is permanently removed from the shelf with no trash or undo and no longer appears in the list |

### US-016: Book isolation between users

**Priority:** high

> As a signed-in user, I want books I do not own to be inaccessible to me, so that no one can see or change another person's books.

| ID | Given | When | Then |
|---|---|---|---|
| AC-034 | I am signed in | I request a book that belongs to another user by its identifier | the book appears as 'not found' and I cannot view, edit, toggle or delete it |

## EPIC-004: Configuration and Platform Constraints

Non-functional and configuration requirements for the bookshelf application. MAX_BOOKS_PER_SHELF is an application-level configuration setting with a default of 50, applied uniformly to all users. The product is delivered as a responsive browser web application backed by PostgreSQL. No email sending, payments or file uploads are part of this version.

Assumptions surfaced here: single-user personal scale with modest traffic and no stated hard deadline; no team sharing or public shelves; MAX_BOOKS_PER_SHELF applies to all users rather than per-user.

### US-017: Configure the per-shelf book limit

**Priority:** medium

> As a operator of the application, I want MAX_BOOKS_PER_SHELF to be an application-level configuration setting with a default of 50, so that the per-shelf book limit can be adjusted without code changes and applies consistently to everyone.

| ID | Given | When | Then |
|---|---|---|---|
| AC-035 | no MAX_BOOKS_PER_SHELF value is explicitly configured | the application runs | the per-shelf book limit defaults to 50 and applies to all users |
| AC-036 | MAX_BOOKS_PER_SHELF is configured to a value such as <configured-limit> | any user adds books to a shelf | that shelf enforces the configured limit for every user and shows 'shelf is full' once it is reached |

### US-018: Responsive web application on PostgreSQL

**Priority:** medium

> As a single personal user, I want to use the app through a responsive browser interface backed by PostgreSQL, so that I can manage my bookshelf on different screen sizes without a native app.

| ID | Given | When | Then |
|---|---|---|---|
| AC-037 | I open the application in a browser | I view it on a narrow (mobile) or wide (desktop) screen | the layout adapts so the sign-in, shelves and books views remain usable |
| AC-038 | the application is running | shelves, books and accounts are created, changed or deleted | the data is persisted in PostgreSQL and is available after the session ends and I sign in again |
| AC-039 | this version of the product | features involving email sending, payments or file uploads are considered | they are confirmed out of scope and are not present in the application |
<!-- sdlc:auto:end epics -->
