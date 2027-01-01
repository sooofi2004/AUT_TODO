package ir.aut.todo.cli;

import ir.aut.todo.domain.*;
import ir.aut.todo.service.*;
import ir.aut.todo.repository.RepositoryException;
import java.io.*;
import java.util.Arrays;
import java.util.Locale;

public final class TodoCli {
    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;
    private final BufferedReader input;
    private final PrintWriter out;
    private final Console console;

    public TodoCli(AuthService auth, ListService lists, TaskService tasks,
                   BufferedReader input, PrintWriter out, Console console) {
        this.auth = auth;
        this.lists = lists;
        this.tasks = tasks;
        this.input = input;
        this.out = out;
        this.console = console;
    }

    public void run() throws IOException {
        out.println("مدیریت کارهای روزانه | داده‌ها فقط تا پایان اجرای برنامه باقی می‌مانند.");
        while (true) {
            menu();
            try {
                String choice = digits(read("انتخاب").strip());
                if (choice.equals("0")) return;
                dispatch(choice);
            } catch (RuleViolation e) {
                out.println(e.getMessage());
            } catch (RepositoryException e) {
                out.println("دسترسی به داده‌ها ممکن نیست. دوباره تلاش کنید.");
            } catch (EOFException e) {
                return;
            }
        }
    }

    private void menu() {
        out.println();
        if (auth.active()) {
            out.println("۳ خروج از حساب  |  ۴ ساخت فهرست  |  ۵ فهرست‌ها  |  ۶ حذف فهرست");
            out.println("۷ افزودن کار  |  ۸ نمایش کارها  |  ۹ ویرایش  |  ۱۰ تغییر وضعیت");
            out.println("۱۱ حذف کار  |  ۱۲ عقب‌افتاده‌ها  |  ۰ پایان برنامه");
        } else {
            out.println("۱ ثبت‌نام  |  ۲ ورود  |  ۰ پایان برنامه");
        }
    }

    private void dispatch(String choice) throws IOException {
        if (!auth.active() && choice.matches("[3-9]|1[0-2]")) {
            throw new RuleViolation("ابتدا وارد حساب شوید.");
        }
        if (auth.active() && (choice.equals("1") || choice.equals("2"))) {
            throw new RuleViolation("ابتدا از حساب خارج شوید.");
        }
        switch (choice) {
            case "1" -> {
                auth.register(read("نام کاربری"), password());
                out.println("حساب ساخته شد. اکنون وارد شوید.");
            }
            case "2" -> {
                auth.login(read("نام کاربری"), password());
                out.println("با موفقیت وارد شدید.");
            }
            case "3" -> {
                auth.logout();
                out.println("از حساب خارج شدید.");
            }
            case "4" -> out.println("شناسهٔ فهرست جدید = " + lists.create(read("نام فهرست")).id());
            case "5" -> showLists();
            case "6" -> {
                lists.delete(id("فهرست"));
                out.println("فهرست حذف شد.");
            }
            case "7" -> add();
            case "8" -> showTasks();
            case "9" -> edit();
            case "10" -> changeStatus();
            case "11" -> delete();
            case "12" -> showOverdue();
            default -> out.println("گزینهٔ نامعتبر");
        }
    }

    private void showLists() {
        var rows = lists.summaries();
        if (rows.isEmpty()) out.println("هنوز فهرستی ندارید.");
        for (var row : rows) {
            out.printf(Locale.ROOT, "#%d | %s | باقی‌مانده = %d%n",
                    row.list().id(), row.list().name().value(), row.remaining());
        }
    }

    private void add() throws IOException {
        long list = id("فهرست");
        lists.get(list);
        Task task = tasks.add(list, read("عنوان"), read("اولویت (کم، متوسط، زیاد)"),
                digits(read("مهلت میلادی (YYYY-MM-DD یا خالی)")));
        out.println("کار اضافه شد.");
        show(task);
    }

    private void showTasks() throws IOException {
        var rows = tasks.list(id("فهرست"));
        if (rows.isEmpty()) out.println("این فهرست خالی است.");
        rows.forEach(this::show);
    }

    private void show(Task task) {
        out.printf(Locale.ROOT, "#%d | %s | %s | %s | %s%n", task.id(), task.title().value(),
                task.priority().label(), task.due() == null ? "بدون مهلت" : task.due(),
                task.done() ? "انجام‌شده" : "انجام‌نشده");
    }

    private void edit() throws IOException {
        Task current = tasks.get(id("کار"));
        if (current.done()) throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست.");
        show(current);
        out.println("برای حفظ هر مقدار، Enter بزنید. برای حذف مهلت، - وارد کنید.");
        String title = change("عنوان جدید");
        String priority = change("اولویت جدید (کم، متوسط، زیاد)");
        String date = change("مهلت جدید (YYYY-MM-DD)");
        if (date != null) date = Text.trim(date).equals("-") ? "" : digits(date);
        show(tasks.edit(current.id(), title, priority, date));
    }

    private String change(String label) throws IOException {
        String value = read(label);
        return value.isEmpty() ? null : value;
    }

    private void changeStatus() throws IOException {
        Task current = tasks.get(id("کار"));
        show(current);
        boolean done = switch (digits(read("وضعیت جدید (۱ انجام‌شده، ۲ انجام‌نشده)").strip())) {
            case "1" -> true;
            case "2" -> false;
            default -> throw new RuleViolation("وضعیت نامعتبر است.");
        };
        show(tasks.mark(current.id(), done));
    }

    private void delete() throws IOException {
        Task task = tasks.get(id("کار"));
        show(task);
        String answer = read("حذف شود؟ (بله / خیر)").strip().toLowerCase(Locale.ROOT);
        boolean confirmed = answer.equals("بله") || answer.equals("y") || answer.equals("yes");
        tasks.delete(task.id(), confirmed);
        out.println(confirmed ? "کار حذف شد." : "حذف لغو شد.");
    }

    private void showOverdue() {
        var rows = tasks.overdue();
        if (rows.isEmpty()) out.println("کار عقب‌افتاده‌ای ندارید.");
        for (var row : rows) {
            out.print(row.listName() + " | ");
            show(row.task());
        }
    }

    private long id(String kind) throws IOException {
        try {
            return Long.parseLong(digits(read("شناسهٔ " + kind).strip()));
        } catch (NumberFormatException e) {
            throw RuleViolation.missing();
        }
    }

    private String read(String label) throws IOException {
        out.print(label + " › ");
        out.flush();
        String value = input.readLine();
        if (value == null) throw new EOFException();
        return value;
    }

    private String password() throws IOException {
        if (console == null) return read("رمز عبور");
        char[] secret = console.readPassword("رمز عبور › ");
        if (secret == null) throw new EOFException();
        try {
            return new String(secret);
        } finally {
            Arrays.fill(secret, '\0');
        }
    }

    private static String digits(String text) {
        var result = new StringBuilder();
        for (char ch : text.toCharArray()) {
            int n = Character.digit(ch, 10);
            if (n >= 0) result.append(n);
            else result.append(ch);
        }
        return result.toString();
    }
}
