package app.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The body of POST /auth/sign-up.
 *
 * @param email the email address to register and later sign in with
 * @param password the plain-text password to store only as a secure hash
 */
public record SignUpRequest(
    @NotBlank(message = "Email address is required.") @Size(max = 320) String email,
    @NotBlank(message = "Password is required.") @Size(max = 128) String password) {}
