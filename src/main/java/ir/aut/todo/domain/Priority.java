package ir.aut.todo.domain;

import java.util.Locale;

public enum Priority {
    LOW("کم"), MEDIUM("متوسط"), HIGH("زیاد");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Priority parse(String input) {
        String value = Text.trim(input).toUpperCase(Locale.ROOT);
        for (Priority p : values()) {
            if (p.name().equals(value) || p.label.equals(value)) return p;
        }
        throw new RuleViolation("اولویت باید کم، متوسط یا زیاد باشد.");
    }
}
