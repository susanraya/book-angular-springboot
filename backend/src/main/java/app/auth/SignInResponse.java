package app.auth;

/**
 * The body returned when POST /auth/sign-in establishes a session.
 *
 * @param token the opaque session token to send on subsequent requests
 */
public record SignInResponse(String token) {}
