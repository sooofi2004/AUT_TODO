package ir.aut.todo.service;

import ir.aut.todo.domain.*;
import java.util.List;

public final class ListService {
    public record Summary(TodoList list, long remaining) {}

    private final Memory db;
    private final Session session;

    public ListService(Memory db, Session session) {
        this.db = db;
        this.session = session;
    }

    public TodoList get(long id) {
        String owner = session.requireUser();
        TodoList list = db.lists.get(id);
        if (list == null || !owner.equals(list.owner())) throw RuleViolation.missing();
        return list;
    }

    public TodoList create(String input) {
        String owner = session.requireUser();
        ListName name = new ListName(input);
        if (db.lists.values().stream().filter(l -> l.owner().equals(owner))
                .anyMatch(l -> l.name().equals(name))) {
            throw new RuleViolation("فهرستی با این نام دارید.");
        }
        TodoList list = new TodoList(db.nextList++, owner, name);
        db.lists.put(list.id(), list);
        return list;
    }

    public List<Summary> summaries() {
        String owner = session.requireUser();
        return db.lists.values().stream().filter(l -> l.owner().equals(owner))
                .map(l -> new Summary(l, db.tasks.values().stream()
                        .filter(t -> t.listId() == l.id() && !t.done()).count()))
                .toList();
    }

    public void delete(long id) {
        get(id);
        if (db.tasks.values().stream().anyMatch(t -> t.listId() == id)) {
            throw new RuleViolation("فقط فهرست خالی قابل حذف است. ابتدا همهٔ کارهای آن را حذف کنید.");
        }
        db.lists.remove(id);
    }
}
