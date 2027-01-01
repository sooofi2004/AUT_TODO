package ir.aut.todo.domain;

import java.time.LocalDate;
import java.util.Objects;

public record Task(long id, long listId, Title title, Priority priority, LocalDate due, boolean done) {
    public Task {
        if (id <= 0 || listId <= 0) throw new IllegalArgumentException("Invalid ID");
        Objects.requireNonNull(title);
        Objects.requireNonNull(priority);
    }

    public Task revise(Title newTitle, Priority newPriority, LocalDate newDue) {
        if (done) throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست.");
        return new Task(id, listId, newTitle, newPriority, newDue, false);
    }

    public Task mark(boolean target) {
        if (done == target) throw new RuleViolation("کار در همین وضعیت است.");
        return new Task(id, listId, title, priority, due, target);
    }

    public boolean overdueOn(LocalDate today) {
        return !done && due != null && due.isBefore(today);
    }
}
