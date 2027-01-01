package ir.aut.todo.domain;

public final class Text {
    private Text() {}

    public static String trim(String value) {
        if (value == null) return "";
        int first = 0;
        int end = value.length();
        while (first < end && space(value.charAt(first))) first++;
        while (end > first && space(value.charAt(end - 1))) end--;
        return value.substring(first, end);
    }

    private static boolean space(char ch) {
        return Character.isSpaceChar(ch) || (ch >= '\t' && ch <= '\r') || ch == 0x85;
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
