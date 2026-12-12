package app.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The body of POST /shelves, creating a shelf owned by the signed-in user.
 *
 * @param name the shelf's name; required, 100 characters or fewer
 */
public record ShelfRequest(
    @NotBlank(message = "A shelf name is required.")
        @Size(max = 100, message = "Shelf names are 100 characters or fewer.")
        String name) {}
