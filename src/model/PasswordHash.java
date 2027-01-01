package model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {
    private final byte[] salt = new byte[16];
    private final byte[] digest;

    public PasswordHash(String password) {
        if (password == null || password.isBlank() || password.codePointCount(0, password.length()) < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
        new SecureRandom().nextBytes(salt);
        digest = hash(password);
    }

    public boolean matches(String raw) {
        return raw != null && MessageDigest.isEqual(digest, hash(raw));
    }

    private byte[] hash(String password) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing failed.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
