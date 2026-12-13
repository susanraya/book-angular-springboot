package app.api;

import java.time.LocalDateTime;

/**
 * A book as returned by the books endpoints.
 *
 * @param id the book's identifier
 * @param shelfId the identifier of the shelf the book belongs to
 * @param title the book's title
 * @param author the book's author
 * @param read whether the book is marked read
 * @param createdAt when the book was added to its shelf
 */
public record BookResponse(
    String id,
    String shelfId,
    String title,
    String author,
    Boolean read,
    LocalDateTime createdAt) {}
