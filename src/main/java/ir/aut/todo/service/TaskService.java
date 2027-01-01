package ir.aut.todo.service;

import ir.aut.todo.domain.*;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

public final class TaskService {
    public record Overdue(String listName, Task task) {}

    private final Memory db;
    private final Session session;
    private final Clock clock;

    public TaskService(Memory db, Session session, Clock clock) {
        this.db = db;
        this.session = session;
        this.clock = clock;
    }

    private TodoList owned(long listId) {
        String owner = session.requireUser();
        TodoList list = db.lists.get(listId);
        if (list == null || !owner.equals(list.owner())) throw RuleViolation.missing();
        return list;
    }

    public Task get(long id) {
        session.requireUser();
        Task task = db.tasks.get(id);
        if (task == null) throw RuleViolation.missing();
        owned(task.listId());
        return task;
    }

    public Task add(long listId, String title, String priority, String due) {
        owned(listId);
        Title checkedTitle = new Title(title);
        Priority checkedPriority = Priority.parse(priority);
        LocalDate checkedDue = deadline(due);
        Task task = new Task(db.nextTask++, listId, checkedTitle, checkedPriority, checkedDue, false);
        db.tasks.put(task.id(), task);
        return task;
    }

    public List<Task> list(long listId) {
        owned(listId);
        return db.tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }

    /** Null preserves a field. An empty deadline removes it. */
    public Task edit(long id, String title, String priority, String due) {
        Task old = get(id);
        Task updated = old.revise(
                title == null ? old.title() : new Title(title),
                priority == null ? old.priority() : Priority.parse(priority),
                due == null ? old.due() : deadline(due));
        db.tasks.put(id, updated);
        return updated;
    }

    public Task mark(long id, boolean done) {
        Task updated = get(id).mark(done);
        db.tasks.put(id, updated);
        return updated;
    }

    public void delete(long id, boolean confirmed) {
        get(id);
        if (confirmed) db.tasks.remove(id);
    }

    public List<Overdue> overdue() {
        String owner = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        return db.lists.values().stream().filter(l -> l.owner().equals(owner))
                .flatMap(l -> db.tasks.values().stream().filter(t -> t.listId() == l.id())
                        .filter(t -> t.overdueOn(today))
                        .map(t -> new Overdue(l.name().value(), t)))
                .sorted(Comparator.comparing((Overdue o) -> o.task().due())
                        .thenComparingLong(o -> o.task().id()))
                .toList();
    }

    private LocalDate deadline(String input) {
        String value = Text.trim(input);
        if (value.isEmpty()) return null;
        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw invalidDate();
        try {
            LocalDate date = LocalDate.parse(value);
            if (date.isBefore(LocalDate.now(clock))) {
                throw new RuleViolation("مهلت نمی‌تواند پیش از امروز باشد.");
            }
            return date;
        } catch (DateTimeParseException ex) {
            throw invalidDate();
        }
    }

    private RuleViolation invalidDate() {
        return new RuleViolation("تاریخ میلادی معتبر به شکل YYYY-MM-DD وارد کنید.");
    }
}
