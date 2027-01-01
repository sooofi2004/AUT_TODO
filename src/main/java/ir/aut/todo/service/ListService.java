package ir.aut.todo.service;

import ir.aut.todo.domain.*;
import ir.aut.todo.repository.*;
import java.util.List;

public final class ListService {
    public record Summary(TodoList list, long remaining) {}

    private final ListRepository lists;
    private final TaskLookup tasks;
    private final Session session;

    public ListService(ListRepository lists, TaskLookup tasks, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public TodoList get(long id) {
        String owner = session.requireUser();
        return lists.findOwned(id, owner).orElseThrow(RuleViolation::missing);
    }

    public TodoList create(String input) {
        String owner = session.requireUser();
        ListName name = new ListName(input);
        if (lists.byOwner(owner).stream()
                .anyMatch(l -> l.name().equals(name))) {
            throw new RuleViolation("فهرستی با این نام دارید.");
        }
        return lists.create(owner, name);
    }

    public List<Summary> summaries() {
        String owner = session.requireUser();
        return lists.byOwner(owner).stream()
                .map(l -> new Summary(l, tasks.byList(l.id()).stream()
                        .filter(t -> !t.done()).count()))
                .toList();
    }

    public void delete(long id) {
        get(id);
        if (!tasks.byList(id).isEmpty()) {
            throw new RuleViolation("فقط فهرست خالی قابل حذف است. ابتدا همهٔ کارهای آن را حذف کنید.");
        }
        lists.delete(id);
    }
}
