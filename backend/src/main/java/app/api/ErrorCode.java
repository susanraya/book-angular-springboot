package app.api;

import org.springframework.http.HttpStatus;

/** Every error an endpoint in this API can return, with its HTTP status and a short message. */
public enum ErrorCode {

  /** Sign-up submitted an email address that already has an account. */
  EMAIL_ALREADY_IN_USE(HttpStatus.CONFLICT, "An account already exists for this email address."),

  /** Sign-in submitted an email that is not registered, or the wrong password for it. */
  INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "The email or password is incorrect."),

  /** A request left a required field blank or otherwise failed validation. */
  VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "A required field is missing or invalid."),

  /** A request carried no session token, or one that is missing, expired or revoked. */
  UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "A valid session is required."),

  /** A shelf was created or renamed with a name the same user already has on another shelf. */
  SHELF_NAME_TAKEN(HttpStatus.CONFLICT, "You already have a shelf with this name."),

  /** The shelf does not exist, or exists but is not owned by the signed-in user. */
  SHELF_NOT_FOUND(HttpStatus.NOT_FOUND, "No such shelf."),

  /** The book does not exist, or exists but is not owned by the signed-in user. */
  BOOK_NOT_FOUND(HttpStatus.NOT_FOUND, "No such book.");

  private final HttpStatus status;
  private final String message;

  ErrorCode(HttpStatus status, String message) {
    this.status = status;
    this.message = message;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public String getMessage() {
    return message;
  }
}
