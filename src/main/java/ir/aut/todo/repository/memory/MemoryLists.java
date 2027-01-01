package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.*;
import ir.aut.todo.repository.*;
import java.util.*;

public final class MemoryLists implements ListRepository {
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<TodoList> findOwned(long id, String owner) {
        return Optional.ofNullable(lists.get(id)).filter(l -> l.owner().equals(owner));
    }

    @Override
    public List<TodoList> byOwner(String owner) {
        return lists.values().stream().filter(l -> l.owner().equals(owner)).toList();
    }

    @Override
    public TodoList create(String owner, ListName name) {
        TodoList list = new TodoList(nextId, owner, name);
        if (byOwner(list.owner()).stream().anyMatch(l -> l.name().equals(name))) {
            throw new RepositoryException("Duplicate list name");
        }
        lists.put(list.id(), list);
        nextId++;
        return list;
    }

    @Override
    public void delete(long id) {
        if (lists.remove(id) == null) throw new RepositoryException("Missing list");
    }
}
