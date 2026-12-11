package app.api;

import org.springframework.http.HttpStatus;

/** Every error an endpoint in this API can return, with its HTTP status and a short message. */
public enum ErrorCode {

  /** Sign-up submitted an email address that already has an account. */
  EMAIL_ALREADY_IN_USE(HttpStatus.CONFLICT, "An account already exists for this email address."),

  /** A request left a required field blank or otherwise failed validation. */
  VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "A required field is missing or invalid.");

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
