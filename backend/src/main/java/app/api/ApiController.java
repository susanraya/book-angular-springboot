package app.api;

import app.Stubs;
import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handlers for API.
 *
 * <p>Endpoints the approved API spec declares without naming a component that owns them.
 *
 * <p>Every handler is a stub returning a placeholder. The shape comes from the approved API spec;
 * the behaviour does not exist yet.
 */
@RestController
public class ApiController {

  /** Authenticate and establish a server-side session; returns an opaque token in the body. */
  @Operation(
      operationId = "post_auth_sign_in",
      summary =
          "Authenticate and establish a server-side session; returns an opaque token in the body.")
  @PostMapping("/auth/sign-in")
  public Map<String, String> postAuthSignIn() {
    return Stubs.notImplemented("POST /auth/sign-in");
  }

  /** Revoke the current session token on the server. */
  @Operation(
      operationId = "post_auth_sign_out",
      summary = "Revoke the current session token on the server.")
  @PostMapping("/auth/sign-out")
  public Map<String, String> postAuthSignOut() {
    return Stubs.notImplemented("POST /auth/sign-out");
  }

  /** Return the signed-in user's identity to confirm the session is valid. */
  @Operation(
      operationId = "get_me",
      summary = "Return the signed-in user's identity to confirm the session is valid.")
  @GetMapping("/me")
  public Map<String, String> getMe() {
    return Stubs.notImplemented("GET /me");
  }

  /** List the signed-in user's own shelves. */
  @Operation(operationId = "get_shelves", summary = "List the signed-in user's own shelves.")
  @GetMapping("/shelves")
  public Map<String, String> getShelves() {
    return Stubs.notImplemented("GET /shelves");
  }

  /** Create a shelf; enforces 100-char limit and per-user name uniqueness. */
  @Operation(
      operationId = "post_shelves",
      summary = "Create a shelf; enforces 100-char limit and per-user name uniqueness.")
  @PostMapping("/shelves")
  public Map<String, String> postShelves() {
    return Stubs.notImplemented("POST /shelves");
  }

  /** Rename an owned shelf under the same length and uniqueness rules. */
  @Operation(
      operationId = "patch_shelves_by_shelfid",
      summary = "Rename an owned shelf under the same length and uniqueness rules.")
  @PatchMapping("/shelves/{shelfId}")
  public Map<String, String> patchShelvesByShelfid(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("PATCH /shelves/{shelfId}");
  }

  /** Delete an owned shelf and cascade-delete its books. */
  @Operation(
      operationId = "delete_shelves_by_shelfid",
      summary = "Delete an owned shelf and cascade-delete its books.")
  @DeleteMapping("/shelves/{shelfId}")
  public Map<String, String> deleteShelvesByShelfid(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("DELETE /shelves/{shelfId}");
  }

  /** List books on an owned shelf newest-first with title, author and read status. */
  @Operation(
      operationId = "get_shelves_by_shelfid_books",
      summary = "List books on an owned shelf newest-first with title, author and read status.")
  @GetMapping("/shelves/{shelfId}/books")
  public Map<String, String> getShelvesByShelfidBooks(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("GET /shelves/{shelfId}/books");
  }

  /** Add a book (title and author required) as not-read; enforces the per-shelf limit. */
  @Operation(
      operationId = "post_shelves_by_shelfid_books",
      summary = "Add a book (title and author required) as not-read; enforces the per-shelf limit.")
  @PostMapping("/shelves/{shelfId}/books")
  public Map<String, String> postShelvesByShelfidBooks(@PathVariable("shelfId") String shelfId) {
    return Stubs.notImplemented("POST /shelves/{shelfId}/books");
  }

  /** Edit an owned book's title and/or author (both remain required) and/or toggle read status. */
  @Operation(
      operationId = "patch_books_by_bookid",
      summary =
          "Edit an owned book's title and/or author (both remain required) and/or toggle read status.")
  @PatchMapping("/books/{bookId}")
  public Map<String, String> patchBooksByBookid(@PathVariable("bookId") String bookId) {
    return Stubs.notImplemented("PATCH /books/{bookId}");
  }

  /** Permanently delete an owned book. */
  @Operation(operationId = "delete_books_by_bookid", summary = "Permanently delete an owned book.")
  @DeleteMapping("/books/{bookId}")
  public Map<String, String> deleteBooksByBookid(@PathVariable("bookId") String bookId) {
    return Stubs.notImplemented("DELETE /books/{bookId}");
  }
}
