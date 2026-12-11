package app.auth;

import java.time.LocalDateTime;

/**
 * The body returned when POST /auth/sign-up creates an account.
 *
 * @param id the new account's identifier
 * @param email the email address the account was registered with
 * @param createdAt when the account was created
 */
public record SignUpResponse(String id, String email, LocalDateTime createdAt) {}
