package ir.aut.todo.domain;

import java.util.Objects;

public record User(String username, PasswordHash passwordHash) {
    public User {
        username = Text.username(username);
        Objects.requireNonNull(passwordHash);
    }

    public static User register(String username, String password) {
        return new User(Text.username(username), PasswordHash.create(password));
    }

    public boolean accepts(String password) {
        return passwordHash.matches(password);
    }
}
