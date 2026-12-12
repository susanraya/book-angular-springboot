package app.shelves;

import app.api.ApiException;
import app.api.ErrorCode;
import app.api.ShelfRequest;
import app.api.ShelfResponse;
import app.auth.AuthService;
import app.model.Shelve;
import app.model.ShelveRepository;
import app.model.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Shelf creation: validates the name, enforces per-user name uniqueness, and persists the new shelf
 * owned by the signed-in user.
 */
@Service
public class ShelfService {

  private final ShelveRepository shelveRepository;
  private final AuthService authService;

  public ShelfService(ShelveRepository shelveRepository, AuthService authService) {
    this.shelveRepository = shelveRepository;
    this.authService = authService;
  }

  /**
   * Creates a shelf named per the request, owned by the user the {@code Authorization} header
   * names.
   *
   * @throws ApiException with {@link ErrorCode#UNAUTHORIZED} when the session is missing or invalid
   * @throws ApiException with {@link ErrorCode#SHELF_NAME_TAKEN} when the user already owns a shelf
   *     with this name
   */
  public ShelfResponse createShelf(String authorizationHeader, ShelfRequest request) {
    User user = authService.requireUser(authorizationHeader);
    String name = request.name().strip();

    if (shelveRepository.existsByUserIdAndNameIgnoreCase(user.getId(), name)) {
      throw new ApiException(ErrorCode.SHELF_NAME_TAKEN);
    }

    Shelve shelve = new Shelve();
    shelve.setId(UUID.randomUUID().toString());
    shelve.setUser(user);
    shelve.setName(name);
    shelve.setCreatedAt(LocalDateTime.now());

    Shelve saved = shelveRepository.save(shelve);
    return toResponse(saved);
  }

  /**
   * Lists the shelves owned by the user the {@code Authorization} header names, oldest first.
   *
   * @throws ApiException with {@link ErrorCode#UNAUTHORIZED} when the session is missing or invalid
   */
  public List<ShelfResponse> listShelves(String authorizationHeader) {
    User user = authService.requireUser(authorizationHeader);
    return shelveRepository.findByUserIdOrderByCreatedAtAsc(user.getId()).stream()
        .map(this::toResponse)
        .toList();
  }

  private ShelfResponse toResponse(Shelve shelve) {
    return new ShelfResponse(
        shelve.getId(), shelve.getName(), shelve.getUser().getId(), shelve.getCreatedAt());
  }
}
