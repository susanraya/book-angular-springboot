package app.api;

import app.Stubs;
import app.auth.AuthService;
import app.shelves.ShelfService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handlers for API.
 *
 * <p>Endpoints the approved API spec declares without naming a component that owns them.
 *
 * <p>Every handler is a stub returning a placeholder, except those implemented for a completed work
 * item. The shape comes from the approved API spec.
 */
@RestController
public class ApiController {

  private final AuthService authService;
  private final ShelfService shelfService;

  public ApiController(AuthService authService, ShelfService shelfService) {
    this.authService = authService;
    this.shelfService = shelfService;
  }

  /** Revoke the current session token on the server. */
  @Operation(
      operationId = "post_auth_sign_out",
      summary = "Revoke the current session token on the server.")
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @PostMapping("/auth/sign-out")
  public SignOutResponse postAuthSignOut(
      @RequestHeader(value = "Authorization", required = false) String authorization) {
    return authService.signOut(authorization);
  }

  /** Return the signed-in user's identity to confirm the session is valid. */
  @Operation(
      operationId = "get_me",
      summary = "Return the signed-in user's identity to confirm the session is valid.")
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @GetMapping("/me")
  public MeResponse getMe(
      @RequestHeader(value = "Authorization", required = false) String authorization) {
    return authService.getMe(authorization);
  }

  /** List the signed-in user's own shelves. */
  @Operation(operationId = "get_shelves", summary = "List the signed-in user's own shelves.")
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @GetMapping("/shelves")
  public List<ShelfResponse> getShelves(
      @RequestHeader(value = "Authorization", required = false) String authorization) {
    return shelfService.listShelves(authorization);
  }

  /** Create a shelf; enforces 100-char limit and per-user name uniqueness. */
  @Operation(
      operationId = "post_shelves",
      summary = "Create a shelf; enforces 100-char limit and per-user name uniqueness.")
  @ApiResponse(
      responseCode = "400",
      description = "The name is missing or longer than 100 characters.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "409",
      description = "The signed-in user already owns a shelf with this name.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping("/shelves")
  public ShelfResponse postShelves(
      @RequestHeader(value = "Authorization", required = false) String authorization,
      @Valid @RequestBody ShelfRequest body) {
    return shelfService.createShelf(authorization, body);
  }

  /** Rename an owned shelf under the same length and uniqueness rules. */
  @Operation(
      operationId = "patch_shelves_by_shelfid",
      summary = "Rename an owned shelf under the same length and uniqueness rules.")
  @ApiResponse(
      responseCode = "400",
      description = "The name is missing or longer than 100 characters.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "404",
      description = "The shelf does not exist, or is not owned by the signed-in user.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "409",
      description = "The signed-in user already owns another shelf with this name.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @PatchMapping("/shelves/{shelfId}")
  public ShelfResponse patchShelvesByShelfid(
      @RequestHeader(value = "Authorization", required = false) String authorization,
      @PathVariable("shelfId") String shelfId,
      @Valid @RequestBody ShelfRequest body) {
    return shelfService.renameShelf(authorization, shelfId, body);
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
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "404",
      description = "The shelf does not exist, or is not owned by the signed-in user.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @GetMapping("/shelves/{shelfId}/books")
  public List<BookResponse> getShelvesByShelfidBooks(
      @RequestHeader(value = "Authorization", required = false) String authorization,
      @PathVariable("shelfId") String shelfId) {
    throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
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
  @ApiResponse(
      responseCode = "400",
      description = "The title or author is missing, or over the length limit.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "404",
      description = "The book does not exist, or is not owned by the signed-in user.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @PatchMapping("/books/{bookId}")
  public BookResponse patchBooksByBookid(
      @RequestHeader(value = "Authorization", required = false) String authorization,
      @PathVariable("bookId") String bookId,
      @Valid @RequestBody BookRequest body) {
    throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
  }

  /** Permanently delete an owned book. */
  @Operation(operationId = "delete_books_by_bookid", summary = "Permanently delete an owned book.")
  @ApiResponse(
      responseCode = "401",
      description = "A valid session is required.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "404",
      description = "The book does not exist, or is not owned by the signed-in user.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @DeleteMapping("/books/{bookId}")
  public void deleteBooksByBookid(
      @RequestHeader(value = "Authorization", required = false) String authorization,
      @PathVariable("bookId") String bookId) {
    throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
  }

  /**
   * Turns a shelf name validation failure (missing or over-long) into a single message that names
   * both the required-name and the 100-character-limit rules, regardless of which one triggered it.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleShelfNameValidation(MethodArgumentNotValidException ex) {
    boolean namesShelfField =
        ex.getBindingResult().getFieldErrors().stream()
            .anyMatch(fieldError -> "name".equals(fieldError.getField()));
    String message =
        namesShelfField
            ? "A shelf name is required and must be 100 characters or fewer."
            : ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(org.springframework.validation.FieldError::getDefaultMessage)
                .orElse(ErrorCode.VALIDATION_ERROR.getMessage());
    return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getStatus())
        .body(new ApiError(ErrorCode.VALIDATION_ERROR.name(), message));
  }
}
