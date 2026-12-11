package app.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import app.auth.AuthService;
import app.model.Session;
import app.model.SessionRepository;
import app.model.User;
import app.model.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiControllerTest {

  @Mock private UserRepository userRepository;
  @Mock private SessionRepository sessionRepository;

  private ApiController controller() {
    return new ApiController(new AuthService(userRepository, sessionRepository));
  }

  private Session validSession(String token) {
    User user = new User();
    user.setId("u-1");
    user.setEmail("alice@example.com");
    Session session = new Session();
    session.setId("s-1");
    session.setToken(token);
    session.setUser(user);
    session.setCreatedAt(LocalDateTime.now());
    session.setExpiresAt(LocalDateTime.now().plusHours(1));
    return session;
  }

  @Test
  void testAc006ReturnsIdentityForAValidSession() {
    ApiController controller = controller();
    Session session = validSession("tok-1");
    when(sessionRepository.findByToken("tok-1")).thenReturn(Optional.of(session));

    MeResponse response = controller.getMe("Bearer tok-1");

    assertThat(response.userId()).isEqualTo("u-1");
    assertThat(response.email()).isEqualTo("alice@example.com");
  }

  @Test
  void testAc006RejectsAMissingAuthorizationHeader() {
    ApiController controller = controller();

    assertThatThrownBy(() -> controller.getMe(null))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
  }

  @Test
  void testAc006RejectsAHeaderThatIsNotABearerToken() {
    ApiController controller = controller();

    assertThatThrownBy(() -> controller.getMe("not-a-bearer-token"))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
  }

  @Test
  void testAc006RejectsAnUnknownToken() {
    ApiController controller = controller();
    when(sessionRepository.findByToken(any())).thenReturn(Optional.empty());

    assertThatThrownBy(() -> controller.getMe("Bearer does-not-exist"))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
  }

  @Test
  void testAc006RejectsAnExpiredSession() {
    ApiController controller = controller();
    Session session = validSession("tok-2");
    session.setExpiresAt(LocalDateTime.now().minusMinutes(1));
    when(sessionRepository.findByToken("tok-2")).thenReturn(Optional.of(session));

    assertThatThrownBy(() -> controller.getMe("Bearer tok-2"))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
  }

  @Test
  void testAc008RevokesTheSessionForAValidToken() {
    ApiController controller = controller();
    Session session = validSession("tok-3");
    when(sessionRepository.findByToken("tok-3")).thenReturn(Optional.of(session));

    SignOutResponse response = controller.postAuthSignOut("Bearer tok-3");

    assertThat(response.signedOut()).isTrue();
    verify(sessionRepository).delete(session);
  }

  @Test
  void testAc008RejectsAMissingAuthorizationHeader() {
    ApiController controller = controller();

    assertThatThrownBy(() -> controller.postAuthSignOut(null))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
    verify(sessionRepository, never()).delete(any(Session.class));
  }

  @Test
  void testAc008RejectsAnUnknownOrAlreadyRevokedToken() {
    ApiController controller = controller();
    when(sessionRepository.findByToken("tok-4")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> controller.postAuthSignOut("Bearer tok-4"))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
  }
}
