package app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import app.api.ApiController;
import app.api.ApiException;
import app.api.ErrorCode;
import app.api.ShelfResponse;
import app.auth.AuthService;
import app.model.Session;
import app.model.SessionRepository;
import app.model.Shelve;
import app.model.ShelveRepository;
import app.model.User;
import app.model.UserRepository;
import app.shelves.ShelfService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for GET /shelves: ownership filtering and the empty-list case. */
@ExtendWith(MockitoExtension.class)
class ShelvesControllerTest {

  @Mock private UserRepository userRepository;
  @Mock private SessionRepository sessionRepository;
  @Mock private ShelveRepository shelveRepository;

  private ApiController controller() {
    AuthService authService = new AuthService(userRepository, sessionRepository);
    return new ApiController(authService, new ShelfService(shelveRepository, authService));
  }

  private Session validSession(String token, User user) {
    Session session = new Session();
    session.setId("s-" + token);
    session.setToken(token);
    session.setUser(user);
    session.setCreatedAt(LocalDateTime.now());
    session.setExpiresAt(LocalDateTime.now().plusHours(1));
    return session;
  }

  private Shelve shelf(String id, String name, User owner) {
    Shelve shelve = new Shelve();
    shelve.setId(id);
    shelve.setName(name);
    shelve.setUser(owner);
    shelve.setCreatedAt(LocalDateTime.now());
    return shelve;
  }

  @Test
  void testAc016ReturnsOnlyShelvesOwnedByTheSignedInUser() {
    ApiController controller = controller();
    User alice = new User();
    alice.setId("u-alice");
    alice.setEmail("alice@example.com");
    Session session = validSession("tok-alice", alice);
    when(sessionRepository.findByToken("tok-alice")).thenReturn(Optional.of(session));
    when(shelveRepository.findByUserIdOrderByCreatedAtAsc("u-alice"))
        .thenReturn(List.of(shelf("sh-1", "Fiction", alice), shelf("sh-2", "Sci-Fi", alice)));

    List<ShelfResponse> response = controller.getShelves("Bearer tok-alice");

    assertThat(response).hasSize(2);
    assertThat(response).extracting(ShelfResponse::name).containsExactly("Fiction", "Sci-Fi");
    assertThat(response).allMatch(s -> s.ownerId().equals("u-alice"));
  }

  @Test
  void testAc016RejectsAMissingSession() {
    ApiController controller = controller();

    assertThatThrownBy(() -> controller.getShelves(null))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
  }

  @Test
  void testAc017ReturnsAnEmptyListForAUserWithNoShelves() {
    ApiController controller = controller();
    User carol = new User();
    carol.setId("u-carol");
    carol.setEmail("carol@example.com");
    Session session = validSession("tok-carol", carol);
    when(sessionRepository.findByToken("tok-carol")).thenReturn(Optional.of(session));
    when(shelveRepository.findByUserIdOrderByCreatedAtAsc("u-carol")).thenReturn(List.of());

    List<ShelfResponse> response = controller.getShelves("Bearer tok-carol");

    assertThat(response).isEmpty();
  }
}
