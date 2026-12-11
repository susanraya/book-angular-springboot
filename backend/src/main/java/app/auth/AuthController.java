package app.auth;

import app.api.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Handlers for account sign-up. */
@RestController
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  /** Create an account with email and password; rejects a duplicate email and blank fields. */
  @Operation(
      operationId = "post_auth_sign_up",
      summary =
          "Create an account with email and password; rejects a duplicate email and blank fields.")
  @ApiResponse(
      responseCode = "400",
      description = "A required field was left blank.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @ApiResponse(
      responseCode = "409",
      description = "An account already exists for this email address.",
      content = @Content(schema = @Schema(implementation = ApiError.class)))
  @PostMapping("/auth/sign-up")
  public SignUpResponse postAuthSignUp(@Valid @RequestBody SignUpRequest body) {
    return authService.signUp(body);
  }
}
