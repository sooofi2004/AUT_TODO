package ir.aut.todo.repository;

import ir.aut.todo.domain.*;
import java.time.LocalDate;
import java.util.Optional;

/** The caller authorizes access. All writes are atomic in the single-user CLI. */
public interface TaskRepository extends TaskLookup {
    /**
     * @return the task, or empty if the ID is unknown
     * @throws RepositoryException if the read fails
     */
    Optional<Task> find(long id);

    /**
     * @return a stored, unfinished task with a fresh ID across all lists.
     *         The deadline may be null. Duplicate titles are allowed.
     * @throws RepositoryException if insertion fails
     */
    Task create(long listId, Title title, Priority priority, LocalDate due);

    /**
     * Replace exactly one task, preserving its ID and list.
     * @throws RepositoryException on unknown ID, list change or storage failure
     */
    void replace(Task task);

    /**
     * Remove a known task in either state after confirmation.
     * @throws RepositoryException if the task vanished or deletion failed
     */
    void delete(long id);
}
