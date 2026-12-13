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
import app.model.Shelve;
import app.model.ShelveRepository;
import app.model.User;
import app.model.UserRepository;
import app.shelves.ShelfService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for the PATCH /shelves/{shelfId} rename handler. */
@ExtendWith(MockitoExtension.class)
class ApiControllerShelfRenameTest {

  @Mock private UserRepository userRepository;
  @Mock private SessionRepository sessionRepository;
  @Mock private ShelveRepository shelveRepository;

  private ApiController controller() {
    AuthService authService = new AuthService(userRepository, sessionRepository);
    return new ApiController(authService, new ShelfService(shelveRepository, authService));
  }

  private Session validSession(String token, String userId) {
    User user = new User();
    user.setId(userId);
    user.setEmail(userId + "@example.com");
    Session session = new Session();
    session.setId("s-" + token);
    session.setToken(token);
    session.setUser(user);
    session.setCreatedAt(LocalDateTime.now());
    session.setExpiresAt(LocalDateTime.now().plusHours(1));
    return session;
  }

  private Shelve shelve(String id, String name, String userId) {
    Shelve shelve = new Shelve();
    shelve.setId(id);
    shelve.setName(name);
    shelve.setCreatedAt(LocalDateTime.now());
    User user = new User();
    user.setId(userId);
    shelve.setUser(user);
    return shelve;
  }

  @Test
  void testAc018RenamesAnOwnedShelfToAnUnusedValidName() {
    ApiController controller = controller();
    Session session = validSession("tok-1", "u-1");
    when(sessionRepository.findByToken("tok-1")).thenReturn(Optional.of(session));
    Shelve existing = shelve("SH-1001", "Fiction", "u-1");
    when(shelveRepository.findByIdAndUserId("SH-1001", "u-1")).thenReturn(Optional.of(existing));
    when(shelveRepository.existsByUserIdAndNameIgnoreCase("u-1", "Classic Novels"))
        .thenReturn(false);
    when(shelveRepository.save(any(Shelve.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    ShelfResponse response =
        controller.patchShelvesByShelfid(
            "Bearer tok-1", "SH-1001", new ShelfRequest("Classic Novels"));

    assertThat(response.id()).isEqualTo("SH-1001");
    assertThat(response.name()).isEqualTo("Classic Novels");
  }

  @Test
  void testAc018RejectsRenamingAShelfNotOwnedByTheRequester() {
    ApiController controller = controller();
    Session session = validSession("tok-2", "u-1");
    when(sessionRepository.findByToken("tok-2")).thenReturn(Optional.of(session));
    when(shelveRepository.findByIdAndUserId("SH-2001", "u-1")).thenReturn(Optional.empty());

    assertThatThrownBy(() ->
            controller.patchShelvesByShelfid(
                "Bearer tok-2", "SH-2001", new ShelfRequest("Hijacked Shelf")))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.SHELF_NOT_FOUND);
    verify(shelveRepository, never()).save(any(Shelve.class));
  }

  @Test
  void testAc019RejectsRenameThatMatchesAnotherOwnedShelf() {
    ApiController controller = controller();
    Session session = validSession("tok-3", "u-1");
    when(sessionRepository.findByToken("tok-3")).thenReturn(Optional.of(session));
    Shelve existing = shelve("SH-1002", "Sci-Fi", "u-1");
    when(shelveRepository.findByIdAndUserId("SH-1002", "u-1")).thenReturn(Optional.of(existing));
    when(shelveRepository.existsByUserIdAndNameIgnoreCase("u-1", "Fiction")).thenReturn(true);

    assertThatThrownBy(() ->
            controller.patchShelvesByShelfid(
                "Bearer tok-3", "SH-1002", new ShelfRequest("Fiction")))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.SHELF_NAME_TAKEN);
    verify(shelveRepository, never()).save(any(Shelve.class));
  }

  @Test
  void testAc020AllowsRenamingAShelfToItsOwnCurrentName() {
    ApiController controller = controller();
    Session session = validSession("tok-4", "u-1");
    when(sessionRepository.findByToken("tok-4")).thenReturn(Optional.of(session));
    Shelve existing = shelve("SH-1001", "Fiction", "u-1");
    when(shelveRepository.findByIdAndUserId("SH-1001", "u-1")).thenReturn(Optional.of(existing));
    when(shelveRepository.save(any(Shelve.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    ShelfResponse response =
        controller.patchShelvesByShelfid("Bearer tok-4", "SH-1001", new ShelfRequest("Fiction"));

    assertThat(response.name()).isEqualTo("Fiction");
    verify(shelveRepository, never()).existsByUserIdAndNameIgnoreCase(any(), any());
  }

  @Test
  void testAc018RequiresAValidSession() {
    ApiController controller = controller();

    assertThatThrownBy(
            () -> controller.patchShelvesByShelfid(null, "SH-1001", new ShelfRequest("Name")))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.UNAUTHORIZED);
  }
}
