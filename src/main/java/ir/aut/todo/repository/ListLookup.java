package ir.aut.todo.repository;

import ir.aut.todo.domain.TodoList;
import java.util.List;
import java.util.Optional;

public interface ListLookup {
    /**
     * @return the owner's list, or empty for both missing and foreign IDs
     * @throws RepositoryException if the read fails
     */
    Optional<TodoList> findOwned(long id, String owner);

    /**
     * @return an immutable snapshot in insertion order, empty if the owner has none
     * @throws RepositoryException if the read fails
     */
    List<TodoList> byOwner(String owner);
}
