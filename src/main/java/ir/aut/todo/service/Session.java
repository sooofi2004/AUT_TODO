package ir.aut.todo.service;

import ir.aut.todo.domain.RuleViolation;

public final class Session {
    private String user;

    String requireUser() {
        if (user == null) throw new RuleViolation("ابتدا وارد حساب شوید.");
        return user;
    }

    boolean active() {
        return user != null;
    }

    void open(String username) {
        user = username;
    }

    void close() {
        user = null;
    }
}
