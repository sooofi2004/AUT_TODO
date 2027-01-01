package ir.aut.todo.repository;

import ir.aut.todo.domain.User;
import java.util.Optional;

/** Keys are trimmed, case-sensitive usernames. Failed writes leave the store intact. */
public interface UserRepository {
    /**
     * @return the matching account, or empty if absent
     * @throws RepositoryException if the read fails
     */
    Optional<User> find(String username);

    /**
     * Insert a new account without overwriting an existing one.
     * @throws RepositoryException on duplicate key or storage failure
     */
    void add(User user);
}
