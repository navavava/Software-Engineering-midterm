package repository;

import model.User;
import java.util.Optional;

/** Storage failures are reported as RepositoryException. */
public interface UserRepository {
    /** Return the user with this trimmed name, or empty if the name is unused. */
    Optional<User> findByName(String name);

    /** Return an unused ID for a new user. */
    int nextId();

    /** Store a new user. Reject an existing name with IllegalArgumentException. */
    void add(User user);
}
