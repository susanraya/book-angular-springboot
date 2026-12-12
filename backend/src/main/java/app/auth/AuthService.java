package app.auth;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.Session;
import app.model.SessionRepository;
import app.model.User;
import app.model.UserRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Account creation and sign-in: validates the email is free, hashes the password, persists the
 * user, and establishes a server-side session on a successful sign-in.
 */
@Service
public class AuthService {

  private static final int SESSION_TOKEN_BYTES = 32;
  private static final int SESSION_DURATION_HOURS = 24;

  private final UserRepository userRepository;
  private final SessionRepository sessionRepository;
  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
  private final SecureRandom secureRandom = new SecureRandom();

  public AuthService(UserRepository userRepository, SessionRepository sessionRepository) {
    this.userRepository = userRepository;
    this.sessionRepository = sessionRepository;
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

  /**
   * Verifies the given email and password and, when they match a registered account, creates a
   * server-side session and returns its opaque token.
   *
   * @throws ApiException with {@link ErrorCode#INVALID_CREDENTIALS} when the email is not
   *     registered or the password does not match, without revealing which one
   */
  public SignInResponse signIn(SignInRequest request) {
    String email = request.email().strip();
    User user =
        userRepository
            .findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ApiException(ErrorCode.INVALID_CREDENTIALS));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
    }

    byte[] tokenBytes = new byte[SESSION_TOKEN_BYTES];
    secureRandom.nextBytes(tokenBytes);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

    LocalDateTime now = LocalDateTime.now();
    Session session = new Session();
    session.setId(UUID.randomUUID().toString());
    session.setToken(token);
    session.setUser(user);
    session.setCreatedAt(now);
    session.setExpiresAt(now.plusHours(SESSION_DURATION_HOURS));
    sessionRepository.save(session);

    return new SignInResponse(token);
  }

  /**
   * Resolves the signed-in user's identity from the {@code Authorization} header of a request.
   *
   * @throws ApiException with {@link ErrorCode#UNAUTHORIZED} when the header is missing, is not a
   *     bearer token, or names a session that does not exist or has expired
   */
  public app.api.MeResponse getMe(String authorizationHeader) {
    Session session = requireValidSession(authorizationHeader);
    User user = session.getUser();
    return new app.api.MeResponse(user.getId(), user.getEmail());
  }

  /**
   * Revokes the session named by the {@code Authorization} header so it can no longer be used to
   * access protected data.
   *
   * @throws ApiException with {@link ErrorCode#UNAUTHORIZED} when the header is missing, is not a
   *     bearer token, or names a session that does not exist or has expired
   */
  public app.api.SignOutResponse signOut(String authorizationHeader) {
    Session session = requireValidSession(authorizationHeader);
    sessionRepository.delete(session);
    return new app.api.SignOutResponse(true);
  }

  /**
   * Resolves the signed-in user from the {@code Authorization} header of a request.
   *
   * @throws ApiException with {@link ErrorCode#UNAUTHORIZED} when the header is missing, is not a
   *     bearer token, or names a session that does not exist or has expired
   */
  public User requireUser(String authorizationHeader) {
    return requireValidSession(authorizationHeader).getUser();
  }

  private Session requireValidSession(String authorizationHeader) {
    String token = extractBearerToken(authorizationHeader);
    return sessionRepository
        .findByToken(token)
        .filter(s -> s.getExpiresAt().isAfter(LocalDateTime.now()))
        .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
  }

  private String extractBearerToken(String authorizationHeader) {
    if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
      throw new ApiException(ErrorCode.UNAUTHORIZED);
    }
    String token = authorizationHeader.substring("Bearer ".length()).strip();
    if (token.isEmpty()) {
      throw new ApiException(ErrorCode.UNAUTHORIZED);
    }
    return token;
  }
}
