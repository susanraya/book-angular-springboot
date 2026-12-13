package app.api;

/**
 * The body returned by GET /me confirming the signed-in user's identity.
 *
 * @param userId the signed-in user's identifier
 * @param email the signed-in user's email address
 */
public record MeResponse(String userId, String email) {}
