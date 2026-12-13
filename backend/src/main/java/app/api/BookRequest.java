package app.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The body of PATCH /books/{bookId}, editing an owned book's title and/or author and/or toggling
 * its read status. Title and author remain required.
 *
 * @param title the book's title; required, 500 characters or fewer
 * @param author the book's author; required, 500 characters or fewer
 * @param read whether the book is marked read
 */
public record BookRequest(
    @NotBlank(message = "A book title is required.")
        @Size(max = 500, message = "Book titles are 500 characters or fewer.")
        String title,
    @NotBlank(message = "A book author is required.")
        @Size(max = 500, message = "Book authors are 500 characters or fewer.")
        String author,
    @NotNull(message = "A read status is required.") Boolean read) {}
