package ir.aut.todo.service;

import ir.aut.todo.domain.*;

public final class AuthService {
    private final Memory db;
    private final Session session;

    public AuthService(Memory db, Session session) {
        this.db = db;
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
        if (db.users.containsKey(username)) {
            throw new RuleViolation("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = User.register(username, password);
        db.users.put(username, user);
    }

    public void login(String name, String password) {
        requireGuest();
        User user = db.users.get(Text.trim(name));
        if (user == null || !user.accepts(password)) {
            throw new RuleViolation("نام کاربری یا رمز عبور نادرست است.");
        }
        session.open(user.username());
    }

    public void logout() {
        session.requireUser();
        session.close();
    }
}
