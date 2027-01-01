package ir.aut.todo.service;

import ir.aut.todo.domain.*;
import ir.aut.todo.repository.*;

public final class AuthService {
    private final UserRepository users;
    private final Session session;

    public AuthService(UserRepository users, Session session) {
        this.users = users;
        this.session = session;
    }

    public boolean active() {
        return session.active();
    }

    private void requireGuest() {
        if (active()) throw new RuleViolation("ابتدا از حساب خارج شوید.");
    }

    public void register(String name, String password) {
        requireGuest();
        String username = Text.username(name);
        if (users.find(username).isPresent()) {
            throw new RuleViolation("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = User.register(username, password);
        users.add(user);
    }

    public void login(String name, String password) {
        requireGuest();
        User user = users.find(Text.trim(name))
                .filter(account -> account.accepts(password))
                .orElseThrow(() -> new RuleViolation("نام کاربری یا رمز عبور نادرست است."));
        session.open(user.username());
    }

    public void logout() {
        session.requireUser();
        session.close();
    }
}
