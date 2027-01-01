package ir.aut.todo.domain;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERATIONS = 600_000;
    private final byte[] salt;
    private final byte[] digest;

    private PasswordHash(byte[] salt, byte[] digest) {
        this.salt = salt;
        this.digest = digest;
    }

    public static PasswordHash create(String password) {
        if (Text.trim(password).isEmpty() || password.codePointCount(0, password.length()) < 8) {
            throw new RuleViolation("رمز عبور باید دست‌کم ۸ نویسه داشته باشد و خالی نباشد.");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return new PasswordHash(salt, derive(password, salt));
    }

    public boolean matches(String password) {
        if (password == null) return false;
        byte[] candidate = derive(password, salt);
        try {
            return MessageDigest.isEqual(digest, candidate);
        } finally {
            Arrays.fill(candidate, (byte) 0);
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, ITERATIONS, 256);
        Arrays.fill(chars, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Password hashing unavailable", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
