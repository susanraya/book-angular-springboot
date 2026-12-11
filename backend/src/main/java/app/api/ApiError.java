package app.api;

/**
 * The error body returned by every endpoint when a request fails.
 *
 * @param code the {@link ErrorCode} constant name identifying what went wrong
 * @param message a short, human-readable explanation of the error
 */
public record ApiError(String code, String message) {}
