package ir.aut.todo.domain;

import java.util.regex.Pattern;

public final class Text {
    private static final Pattern EDGES = Pattern.compile("(?U)^\\s+|\\s+$");

    private Text() {}

    public static String trim(String value) {
        return value == null ? "" : EDGES.matcher(value).replaceAll("");
    }

    static String checked(String input, int limit, String field) {
        String value = trim(input);
        if (value.isEmpty() || value.codePointCount(0, value.length()) > limit) {
            throw new RuleViolation(field + " باید بین ۱ و " + limit + " نویسه باشد.");
        }
        return value;
    }

    public static String username(String input) {
        String name = trim(input);
        if (name.isEmpty()) throw new RuleViolation("نام کاربری الزامی است.");
        return name;
    }
}
