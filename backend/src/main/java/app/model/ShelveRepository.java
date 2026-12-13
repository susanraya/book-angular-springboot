package app.model;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Reads and writes Shelve rows; Spring Data implements it. */
public interface ShelveRepository extends JpaRepository<Shelve, String> {

  boolean existsByUserIdAndNameIgnoreCase(String userId, String name);

  List<Shelve> findByUserIdOrderByCreatedAtAsc(String userId);

  Optional<Shelve> findByIdAndUserId(String id, String userId);
}
