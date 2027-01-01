package ir.aut.todo.repository;

import ir.aut.todo.domain.Task;
import java.util.List;

public interface TaskLookup {
    /**
     * @return an immutable snapshot in insertion order, including completed tasks,
     *         or an empty list if there are no tasks for the ID
     * @throws RepositoryException if the read fails
     */
    List<Task> byList(long listId);
}
