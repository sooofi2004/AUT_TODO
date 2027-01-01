package ir.aut.todo.domain;

import java.util.Objects;

public record TodoList(long id, String owner, ListName name) {
    public TodoList {
        if (id <= 0) throw new IllegalArgumentException("Invalid list ID");
        owner = Text.username(owner);
        Objects.requireNonNull(name);
    }
}
