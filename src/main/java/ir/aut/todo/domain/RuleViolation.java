package ir.aut.todo.domain;

public final class RuleViolation extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RuleViolation(String message) {
        super(message);
    }

    public static RuleViolation missing() {
        return new RuleViolation("مورد یافت نشد");
    }
}
