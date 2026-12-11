package app.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The body of POST /auth/sign-in.
 *
 * @param email the account's registered email address
 * @param password the account's plain-text password to verify against the stored hash
 */
public record SignInRequest(
    @NotBlank(message = "Email address is required.") @Size(max = 320) String email,
    @NotBlank(message = "Password is required.") @Size(max = 128) String password) {}
