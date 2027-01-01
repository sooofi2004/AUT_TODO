package ir.aut.todo;

import ir.aut.todo.domain.*;
import ir.aut.todo.repository.*;
import ir.aut.todo.repository.memory.*;
import ir.aut.todo.service.*;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class RepositoryTest {
    private int checks;

    public static void main(String[] args) throws Exception {
        var suite = new RepositoryTest();
        suite.users();
        suite.lists();
        suite.tasks();
        suite.readFailure();
        suite.failedUpdate();
        suite.interruptedPrompts();
        System.out.println("Repository and CLI: " + suite.checks + " checks passed");
    }

    private void users() {
        UserRepository repo = new MemoryUsers();
        eq(Optional.empty(), repo.find("a"));
        var user = User.register("a", "password1");
        repo.add(user);
        eq(Optional.of(user), repo.find("a"));
        fails(RepositoryException.class, () -> repo.add(user));
        eq(user, repo.find("a").orElseThrow());
        eq(false, user.toString().contains("password1"));
    }

    private void lists() {
        ListRepository repo = new MemoryLists();
        var name = new ListName("shopping");
        eq(List.of(), repo.byOwner("a"));
        eq(Optional.empty(), repo.findOwned(99, "a"));
        var one = repo.create("a", name);
        eq(Optional.empty(), repo.findOwned(one.id(), "b"));
        eq(Optional.of(one), repo.findOwned(one.id(), "a"));
        fails(RepositoryException.class, () -> repo.create("a", name));
        eq(2L, repo.create("b", name).id());
        var original = repo.byOwner("a");
        fails(UnsupportedOperationException.class, original::clear);
        repo.delete(one.id());
        eq(List.of(one), original);
        eq(List.of(), repo.byOwner("a"));
        fails(RepositoryException.class, () -> repo.delete(one.id()));
    }

    private void tasks() {
        TaskRepository repo = new MemoryTasks();
        eq(Optional.empty(), repo.find(1));
        eq(List.of(), repo.byList(1));
        Task t = repo.create(1, new Title("read"), Priority.HIGH, null);
        eq(2L, repo.create(2, t.title(), t.priority(), null).id());
        var snapshot = repo.byList(1);
        fails(UnsupportedOperationException.class, snapshot::clear);
        fails(RepositoryException.class, () -> repo.replace(
                new Task(t.id(), 2, t.title(), t.priority(), null, false)));
        eq(t, repo.find(t.id()).orElseThrow());
        repo.replace(t.mark(true));
        eq(List.of(t), snapshot);
        eq(List.of(t.mark(true)), repo.byList(1));
        repo.delete(t.id());
        fails(RepositoryException.class, () -> repo.replace(t));
        fails(RepositoryException.class, () -> repo.delete(t.id()));
        eq(List.of(), repo.byList(1));
    }

    private void readFailure() throws Exception {
        var session = new Session();
        var unavailable = new UserRepository() {
            public Optional<User> find(String name) {
                throw new RepositoryException("offline");
            }
            public void add(User user) {
                throw new AssertionError("Write after failed read");
            }
        };
        var auth = new AuthService(unavailable, session);
        fails(RepositoryException.class, () -> auth.register("a", "password1"));
        var lists = new MemoryLists();
        var tasks = new MemoryTasks();
        var app = new Main.Application(auth, new ListService(lists, tasks, session),
                new TaskService(tasks, lists, session, Clock.systemUTC()));
        String output = AcceptanceTest.cli(app, "2", "a", "password1", "0");
        eq(true, output.contains("دسترسی به داده‌ها ممکن نیست"));
        eq(false, output.contains("مورد یافت نشد"));
        eq(false, auth.active());
    }

    private void failedUpdate() {
        var session = new Session();
        var auth = new AuthService(new MemoryUsers(), session);
        auth.register("a", "password1");
        auth.login("a", "password1");
        var lists = new MemoryLists();
        lists.create("a", new ListName("today"));
        var task = new Task(1, 1, new Title("read"), Priority.LOW, null, false);
        TaskRepository unavailable = new TaskRepository() {
            public Optional<Task> find(long id) { return Optional.of(task); }
            public List<Task> byList(long id) { throw new RepositoryException("offline"); }
            public Task create(long listId, Title title, Priority priority, java.time.LocalDate due) {
                throw new RepositoryException("offline");
            }
            public void replace(Task updated) { throw new RepositoryException("offline"); }
            public void delete(long id) { throw new RepositoryException("offline"); }
        };
        var service = new TaskService(unavailable, lists, session, Clock.systemUTC());
        var listService = new ListService(lists, unavailable, session);
        fails(RepositoryException.class, () -> service.edit(1, "new", "high", ""));
        eq(task, service.get(1));
        fails(RepositoryException.class, () -> service.mark(1, true));
        eq(false, service.get(1).done());
        fails(RepositoryException.class, () -> listService.delete(1));
        eq(1, lists.byOwner("a").size());
        fails(RepositoryException.class, listService::summaries);
        fails(RepositoryException.class, service::overdue);
    }

    private void interruptedPrompts() throws Exception {
        var app = Main.create(Clock.systemUTC());
        AcceptanceTest.cli(app, "1", "a", "password1", "2", "a", "password1", "4", "x",
                "7", "1", "task", "low", "", "11", "1");
        Task first = app.tasks().get(1);
        eq("task", first.title().value());
        AcceptanceTest.cli(app, "9", "1", "new title", "high");
        eq(first, app.tasks().get(1));
        AcceptanceTest.cli(app, "10", "1", "3", "11", "1", "maybe", "0");
        eq(first, app.tasks().get(1));
        var text = AcceptanceTest.cli(app, "8", "not-a-number", "0");
        eq(true, text.contains("مورد یافت نشد"));
        eq(false, Main.create(Clock.systemUTC()).auth().active());
    }

    private void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("Unexpected value: " + actual);
        checks++;
    }

    private void fails(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException failure) {
            if (!type.isInstance(failure)) throw failure;
            checks++;
            return;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
