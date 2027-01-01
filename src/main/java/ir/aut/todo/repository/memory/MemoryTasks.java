package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.*;
import ir.aut.todo.repository.*;
import java.time.LocalDate;
import java.util.*;

public final class MemoryTasks implements TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<Task> find(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> byList(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }

    @Override
    public Task create(long listId, Title title, Priority priority, LocalDate due) {
        Task task = new Task(nextId, listId, title, priority, due, false);
        tasks.put(task.id(), task);
        nextId++;
        return task;
    }

    @Override
    public void replace(Task task) {
        Task old = tasks.get(task.id());
        if (old == null || task.listId() != old.listId()) {
            throw new RepositoryException("Unknown task or changed list");
        }
        tasks.put(task.id(), task);
    }

    @Override
    public void delete(long id) {
        if (tasks.remove(id) == null) throw new RepositoryException("Missing task");
    }
}
