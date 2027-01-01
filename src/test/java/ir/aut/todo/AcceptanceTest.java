package ir.aut.todo;

import ir.aut.todo.domain.*;
import ir.aut.todo.service.*;
import java.io.*;
import java.time.*;
import java.util.List;
import java.util.Objects;

public final class AcceptanceTest {
    private static final String PASSWORD = "a sample pass";
    private static final String LOGIN = "ابتدا وارد حساب شوید.";
    private static final String MISSING = "مورد یافت نشد";
    private final TestClock clock = new TestClock();
    private final Main.Application app = Main.create(clock);
    private final AuthService auth = app.auth();
    private final ListService lists = app.lists();
    private final TaskService tasks = app.tasks();
    private final int[] checks = new int[13];
    private int story;

    private static final class TestClock extends Clock {
        LocalDate today = LocalDate.of(2028, 2, 28);
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(instant(), zone); }
        public Instant instant() { return today.atStartOfDay(getZone()).toInstant(); }
    }

    public static void main(String[] args) throws Exception {
        AcceptanceTest suite = new AcceptanceTest();
        suite.accounts();
        suite.listRules();
        suite.taskRules();
        suite.isolation();
        suite.deadlines();
        suite.terminal();
        int total = 0;
        for (int i = 1; i <= 12; i++) {
            System.out.printf("US%02d   %2d checks   PASS%n", i, suite.checks[i]);
            total += suite.checks[i];
        }
        System.out.println("Total: " + total + " checks passed");
    }

    private void accounts() {
        story = 1;
        reject(() -> auth.register("  ", PASSWORD));
        reject(() -> auth.register(null, PASSWORD));
        reject(() -> auth.register("ava", null));
        reject(() -> auth.register("ava", "        "));
        reject(() -> auth.register("ava", "1234567"));
        reject(() -> auth.register("ava", "🌸".repeat(7)));
        auth.register("  ava  ", PASSWORD);
        reject(() -> auth.register("ava", "abcdefgh"));
        auth.register("bea", "12345678");
        eq(false, auth.active());
        story = 2;
        reject(() -> auth.login("x", PASSWORD));
        eq(false, auth.active());
        reject(() -> auth.login("ava", "wrong"));
        eq(false, auth.active());
        reject(() -> auth.login("ava", null));
        auth.login(" ava ", PASSWORD);
        eq(true, auth.active());
        reject(() -> auth.login("bea", "12345678"));
        reject(() -> auth.register("eve", PASSWORD));
        story = 3;
        auth.logout();
        eq(false, auth.active());
        reject(LOGIN, auth::logout);
        reject(LOGIN, () -> lists.create("x"));
        reject(LOGIN, lists::summaries);
        reject(LOGIN, () -> lists.delete(1));
        reject(LOGIN, () -> tasks.add(1, "a", "کم", ""));
        reject(LOGIN, () -> tasks.list(1));
        reject(LOGIN, () -> tasks.edit(1, "b", null, null));
        reject(LOGIN, () -> tasks.mark(1, true));
        reject(LOGIN, () -> tasks.delete(1, true));
        reject(LOGIN, tasks::overdue);
        reject(LOGIN, () -> tasks.get(1));
        reject(LOGIN, () -> lists.get(1));
        auth.login("ava", PASSWORD);
    }

    private void listRules() {
        story = 5;
        eq(List.of(), lists.summaries());
        story = 4;
        reject(() -> lists.create("  "));
        reject(() -> lists.create("\u00a0"));
        reject(() -> lists.create("a".repeat(41)));
        eq(1L, lists.create("  A  ").id());
        eq("A", lists.get(1).name().value());
        reject(() -> lists.create(" A"));
        eq(2L, lists.create("گل".repeat(20)).id());
        eq(3L, lists.create("🍒".repeat(40)).id());
        eq(3, lists.summaries().size());
        story = 5;
        eq(0L, remaining(1));
        eq(0L, remaining(2));
        eq("A", lists.summaries().get(0).list().name().value());
        story = 6;
        lists.delete(3);
        reject(MISSING, () -> lists.get(3));
        reject(MISSING, () -> lists.delete(999));
        eq(2, lists.summaries().size());
    }

    private void taskRules() {
        story = 7;
        reject(() -> tasks.add(1, "  ", "کم", ""));
        reject(() -> tasks.add(1, "a".repeat(81), "کم", ""));
        reject(() -> tasks.add(1, "test", "urgent", ""));
        reject(() -> tasks.add(1, "test", null, ""));
        for (String value : List.of("2028-02-27", "2028-02-30", "2029-02-29",
                "2028-13-01", "28/02/2028", "2028-2-29", "tomorrow")) {
            reject(() -> tasks.add(1, "test", "زیاد", value));
        }
        Task first = tasks.add(1, "  x  ", "کم", "");
        eq(1L, first.id());
        eq("x", first.title().value());
        eq(null, first.due());
        eq(Priority.LOW, first.priority());
        eq(false, first.done());
        Task second = tasks.add(1, "x", "متوسط", "2028-02-28");
        eq(2L, second.id());
        eq(clock.today, second.due());
        eq(Priority.MEDIUM, second.priority());
        Task third = tasks.add(1, "a".repeat(80), "زیاد", "2028-02-29");
        eq(Priority.HIGH, third.priority());
        eq(LocalDate.of(2028, 2, 29), third.due());
        story = 8;
        eq(List.of(first, second, third), tasks.list(1));
        eq(List.of(), tasks.list(2));
        reject(MISSING, () -> tasks.list(99));
        story = 9;
        reject(() -> tasks.edit(1, "changed", "زیاد", "2028-02-31"));
        eq(first, tasks.get(1));
        reject(() -> tasks.edit(1, "changed", "bad", "2028-02-29"));
        eq(first, tasks.get(1));
        reject(() -> tasks.edit(1, " ", "کم", null));
        reject(() -> tasks.edit(1, "x".repeat(81), "کم", null));
        reject(() -> tasks.edit(1, null, null, "2028-02-27"));
        eq(first, tasks.get(1));
        var revised = tasks.edit(1, "  y ", "high", "2028-03-01");
        eq("y", revised.title().value());
        eq(Priority.HIGH, revised.priority());
        eq(LocalDate.of(2028, 3, 1), revised.due());
        eq(null, tasks.edit(1, null, null, "").due());
        eq("y", tasks.get(1).title().value());
        story = 10;
        eq(3L, remaining(1));
        reject(() -> tasks.mark(1, false));
        eq(true, tasks.mark(1, true).done());
        eq(2L, remaining(1));
        reject(() -> tasks.mark(1, true));
        eq(2L, remaining(1));
        story = 9;
        var done = tasks.get(1);
        reject(() -> tasks.edit(1, "z", null, null));
        eq(done, tasks.get(1));
        story = 10;
        eq(false, tasks.mark(1, false).done());
        eq(3L, remaining(1));
        story = 11;
        tasks.delete(1, false);
        eq("y", tasks.get(1).title().value());
        tasks.delete(1, true);
        reject(MISSING, () -> tasks.get(1));
        tasks.mark(2, true);
        tasks.delete(2, false);
        eq(true, tasks.get(2).done());
        tasks.delete(2, true);
        eq(List.of(third), tasks.list(1));
        story = 6;
        reject(() -> lists.delete(1));
        tasks.mark(3, true);
        eq(0L, remaining(1));
        reject(() -> lists.delete(1));
        eq(1, tasks.list(1).size());
    }

    private void isolation() {
        auth.logout();
        auth.login("bea", "12345678");
        story = 5;
        eq(List.of(), lists.summaries());
        story = 4;
        eq("A", lists.create("A").name().value());
        for (long id : new long[]{1, 999}) {
            story = 6;
            reject(MISSING, () -> lists.delete(id));
            story = 7;
            reject(MISSING, () -> tasks.add(id, "", "?", "invalid"));
            story = 8;
            reject(MISSING, () -> tasks.list(id));
        }
        for (long id : new long[]{3, 999}) {
            story = 9;
            reject(MISSING, () -> tasks.edit(id, "bad", null, null));
            story = 10;
            reject(MISSING, () -> tasks.mark(id, false));
            story = 11;
            reject(MISSING, () -> tasks.delete(id, true));
        }
        tasks.add(4, "private", "low", "2028-02-28");
        auth.logout();
        auth.login("ava", PASSWORD);
        eq(true, tasks.get(3).done());
        eq(2, lists.summaries().size());
    }

    private void deadlines() throws IOException {
        story = 12;
        Task five = tasks.add(2, "early", "low", "2028-02-28");
        Task six = tasks.add(1, "same", "low", "2028-02-28");
        Task seven = tasks.add(2, "later", "high", "2028-02-29");
        tasks.add(2, "no date", "low", "");
        tasks.add(2, "today", "low", "2028-03-01");
        tasks.add(2, "future", "low", "2028-03-02");
        eq(List.of(), tasks.overdue());
        clock.today = LocalDate.of(2028, 3, 1);
        eq(List.of(five, six, seven), tasks.overdue().stream().map(TaskService.Overdue::task).toList());
        eq("A", tasks.overdue().get(1).listName());
        String output = cli(app, "12", "0");
        has(output, "A | #6 | same");
        eq(true, output.indexOf("#5 | early") < output.indexOf("#6 | same"));
        eq(false, output.contains("private"));
        tasks.mark(5, true);
        eq(2, tasks.overdue().size());
        tasks.mark(5, false);
        eq(3, tasks.overdue().size());
        eq(five.due(), tasks.edit(5, "renamed", null, null).due());
        tasks.edit(5, null, null, "");
        eq(2, tasks.overdue().size());
    }

    private void terminal() throws IOException {
        var fresh = Main.create(clock);
        String output = cli(fresh, "۱", "نیما", PASSWORD, "۲", "نیما", PASSWORD, "۵",
                "۴", "درس", "۸", "۱", "۷", "۱", "تمرین", "زیاد", "۲۰۲۸-۰۳-۰۲",
                "۹", "۱", "", "", "-", "۱۰", "۱", "۱", "۵", "۶", "۱", "۱۱", "۱",
                "خیر", "۸", "۱", "۱۱", "۱", "بله", "۶", "۱", "۱۲", "۳", "۵", "۰");
        story = 1;
        has(output, "حساب ساخته شد");
        eq(false, output.contains(PASSWORD));
        story = 2;
        has(output, "با موفقیت وارد شدید");
        story = 3;
        has(output, LOGIN);
        story = 4;
        has(output, "شناسهٔ فهرست جدید = 1");
        story = 5;
        has(output, "هنوز فهرستی ندارید");
        has(output, "#1 | درس | باقی‌مانده = 0");
        story = 6;
        has(output, "فقط فهرست خالی");
        has(output, "فهرست حذف شد");
        story = 7;
        has(output, "کار اضافه شد");
        story = 8;
        has(output, "این فهرست خالی است");
        has(output, "#1 | تمرین | زیاد | 2028-03-02 | انجام‌نشده");
        story = 9;
        has(output, "تمرین | زیاد | بدون مهلت | انجام‌نشده");
        story = 10;
        has(output, "تمرین | زیاد | بدون مهلت | انجام‌شده");
        story = 11;
        has(output, "حذف لغو شد");
        has(output, "کار حذف شد");
        story = 12;
        has(output, "کار عقب‌افتاده‌ای ندارید");
    }

    static String cli(Main.Application app, String... lines) throws IOException {
        var buffer = new StringWriter();
        var reader = new BufferedReader(new StringReader(String.join("\n", lines) + "\n"));
        app.cli(reader, new PrintWriter(buffer, true), null).run();
        return buffer.toString();
    }

    private long remaining(long id) {
        return lists.summaries().stream().filter(row -> row.list().id() == id)
                .findFirst().orElseThrow().remaining();
    }

    private void has(String actual, String expected) {
        if (!actual.contains(expected)) throw new AssertionError("Missing: " + expected);
        checks[story]++;
    }

    private void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("US" + story + " expected " + expected + ", got " + actual);
        }
        checks[story]++;
    }

    private void reject(Runnable action) {
        reject(null, action);
    }

    private void reject(String message, Runnable action) {
        try {
            action.run();
        } catch (RuleViolation ex) {
            if (message != null && !message.equals(ex.getMessage())) throw new AssertionError(ex);
            checks[story]++;
            return;
        }
        throw new AssertionError("US" + story + " unexpectedly succeeded");
    }
}
