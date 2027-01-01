package ir.aut.todo.repository;

import ir.aut.todo.domain.ListName;
import ir.aut.todo.domain.TodoList;

/** A failed write changes no data. The service checks the owner and emptiness. */
public interface ListRepository extends ListLookup {
    /**
     * @return a stored list with a fresh ID and a name unique to this owner
     * @throws RepositoryException on duplicate owner/name pair or storage failure
     */
    TodoList create(String owner, ListName name);

    /**
     * Remove a known empty list after authorization.
     * @throws RepositoryException if the list vanished or deletion failed
     */
    void delete(long id);
}
