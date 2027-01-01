package ir.aut.todo.domain;

public final class RuleViolation extends RuntimeException {
    public RuleViolation(String message) {
        super(message);
    }

    public static RuleViolation missing() {
        return new RuleViolation("مورد یافت نشد");
    }
}
