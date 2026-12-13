package app.api;

import java.time.LocalDateTime;

/**
 * A shelf as returned by the shelves endpoints.
 *
 * @param id the shelf's identifier
 * @param name the shelf's name
 * @param ownerId the identifier of the user who owns the shelf
 * @param createdAt when the shelf was created
 */
public record ShelfResponse(String id, String name, String ownerId, LocalDateTime createdAt) {}
