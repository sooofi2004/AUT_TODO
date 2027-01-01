package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.User;
import ir.aut.todo.repository.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class MemoryUsers implements UserRepository {
    private final Map<String, User> users = new HashMap<>();

    @Override
    public Optional<User> find(String username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public void add(User user) {
        if (users.putIfAbsent(user.username(), user) != null) {
            throw new RepositoryException("Duplicate username");
        }
    }
}
