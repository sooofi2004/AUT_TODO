package ir.aut.todo;

import ir.aut.todo.cli.TodoCli;
import ir.aut.todo.service.*;
import ir.aut.todo.repository.memory.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public final class Main {
    private Main() {}

    public record Application(AuthService auth, ListService lists, TaskService tasks) {
        public TodoCli cli(BufferedReader input, PrintWriter output, Console console) {
            return new TodoCli(auth, lists, tasks, input, output, console);
        }
    }

    public static Application create(Clock clock) {
        var users = new MemoryUsers();
        var lists = new MemoryLists();
        var tasks = new MemoryTasks();
        Session session = new Session();
        return new Application(new AuthService(users, session),
                new ListService(lists, tasks, session),
                new TaskService(tasks, lists, session, clock));
    }

    public static void main(String[] args) throws IOException {
        Console console = System.console();
        Reader input = console == null
                ? new InputStreamReader(System.in, StandardCharsets.UTF_8) : console.reader();
        PrintWriter output = console == null
                ? new PrintWriter(System.out, true, StandardCharsets.UTF_8) : console.writer();
        create(Clock.systemDefaultZone()).cli(new BufferedReader(input), output, console).run();
    }
}
