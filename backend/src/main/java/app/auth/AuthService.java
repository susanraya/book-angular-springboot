package app.auth;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.User;
import app.model.UserRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Account creation: validates the email is free, hashes the password, persists the user. */
@Service
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AuthService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  /**
   * Creates a new account for the given email and password.
   *
   * @throws ApiException with {@link ErrorCode#EMAIL_ALREADY_IN_USE} when the email is taken
   */
  public SignUpResponse signUp(SignUpRequest request) {
    String email = request.email().strip();
    if (userRepository.existsByEmailIgnoreCase(email)) {
      throw new ApiException(ErrorCode.EMAIL_ALREADY_IN_USE);
    }

    User user = new User();
    user.setId(UUID.randomUUID().toString());
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setCreatedAt(LocalDateTime.now());

    User saved = userRepository.save(user);
    return new SignUpResponse(saved.getId(), saved.getEmail(), saved.getCreatedAt());
  }
}
