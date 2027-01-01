package ir.aut.todo;

import ir.aut.todo.domain.*;
import java.io.IOException;
import java.time.*;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class RegressionTest {
    private static final Instant NOW = Instant.parse("2028-02-28T21:30:00Z");
    private static final ZoneId TEHRAN = ZoneId.of("Asia/Tehran");
    private final Main.Application app = Main.create(Clock.fixed(NOW, TEHRAN));
    private int checks;

    public static void main(String[] args) throws IOException {
        var tests = new RegressionTest();
        tests.textAndDates();
        tests.locales();
        tests.editAndDelete();
        tests.accountBoundary();
        System.out.println("Regression: " + tests.checks + " checks passed");
    }

    private void textAndDates() {
        eq("a  b", Text.trim("\u00a0a  b\u2003"));
        eq("", Text.trim("\t \u0085\n"));
        eq("می‌روم", Text.trim("  می‌روم  "));
        reject(() -> new Title("a" + " ".repeat(10_000) + "b"));
        app.auth().register("  مریم ", " کلمه عبور ");
        reject(() -> app.auth().login("مریم", "کلمه عبور"));
        app.auth().login("مریم", " کلمه عبور ");
        app.lists().create("  کلاس  ");
        eq("کلاس", app.lists().get(1).name().value());
        eq(LocalDate.of(2028, 2, 28), LocalDate.ofInstant(NOW, ZoneOffset.UTC));
        eq(LocalDate.of(2028, 2, 29), LocalDate.ofInstant(NOW, TEHRAN));
        reject(() -> app.tasks().add(1, "قبل", "کم", "2028-02-28"));
        Task task = app.tasks().add(1, "تمرین", "کم", "2028-02-29");
        eq(1L, task.id());
        eq(List.of(), app.tasks().overdue());
    }

    private void locales() throws IOException {
        var previous = Locale.getDefault(Locale.Category.FORMAT);
        try {
            for (String tag : List.of("en-US", "fa-IR", "ar-EG")) {
                Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag(tag));
                String output = AcceptanceTest.cli(app, "۵", "۸", "١", "0");
                eq(true, output.contains("#1 | کلاس | باقی‌مانده = 1"));
                eq(true, output.contains("#1 | تمرین | کم | 2028-02-29 | انجام‌نشده"));
            }
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, previous);
        }
    }

    private void editAndDelete() throws IOException {
        Task original = app.tasks().get(1);
        for (String invalid : List.of("   ", "\u00a0", "\t", "۲۰۲۸-۰۲-۳۰")) {
            String out = AcceptanceTest.cli(app, "۹", "۱", "جدید", "زیاد", invalid, "0");
            eq(true, out.contains("تاریخ میلادی معتبر"));
            eq(original, app.tasks().get(1));
        }
        AcceptanceTest.cli(app, "9", "1", "", "", "", "0");
        eq(original, app.tasks().get(1));
        AcceptanceTest.cli(app, "9", "1", "", "", "\u00a0-\u00a0", "0");
        eq(null, app.tasks().get(1).due());
        AcceptanceTest.cli(app, "9", "1", "", "", "۲۰۲۸-۰۳-۰۱", "0");
        eq(LocalDate.of(2028, 3, 1), app.tasks().get(1).due());
        Task done = app.tasks().mark(1, true);
        AcceptanceTest.cli(app, "11", "1", "", "0");
        eq(done, app.tasks().get(1));
        eq(0L, app.lists().summaries().get(0).remaining());
        reject(() -> app.lists().delete(1));
    }

    private void accountBoundary() throws IOException {
        app.auth().logout();
        String guest = AcceptanceTest.cli(app, "4", "5", "6", "7", "8", "9", "10", "11", "12", "0");
        eq(9, guest.split("ابتدا وارد حساب شوید\\.", -1).length - 1);
        app.auth().register("نگین", "pass-1234");
        app.auth().login("نگین", "pass-1234");
        eq(List.of(), app.lists().summaries());
        String foreign = AcceptanceTest.cli(app, "9", "1", "10", "1", "11", "1", "0");
        eq(3, foreign.split("مورد یافت نشد", -1).length - 1);
        eq(false, foreign.contains("تمرین"));
        eq(false, foreign.contains("حذف شود؟"));
        app.auth().logout();
        app.auth().login("مریم", " کلمه عبور ");
        eq(true, app.tasks().get(1).done());
        app.tasks().delete(1, true);
        app.lists().delete(1);
        eq(List.of(), app.lists().summaries());
    }

    private void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
        checks++;
    }

    private void reject(Runnable operation) {
        try {
            operation.run();
        } catch (RuleViolation error) {
            checks++;
            return;
        }
        throw new AssertionError("The operation should have been rejected");
    }
}
