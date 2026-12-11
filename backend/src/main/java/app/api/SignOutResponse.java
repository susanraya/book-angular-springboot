package app.api;

/**
 * The body returned when POST /auth/sign-out revokes the current session.
 *
 * @param signedOut true once the session token has been revoked server-side
 */
public record SignOutResponse(boolean signedOut) {}
