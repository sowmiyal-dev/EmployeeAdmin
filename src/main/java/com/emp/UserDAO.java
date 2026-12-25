package com.emp;

import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserDAO {
    private final JdbcTemplate jdbc;

    public UserDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // returns false if the username is already taken
    public boolean register(String username, String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String stored = Base64.getEncoder().encodeToString(salt) + ":" + hash(password, salt);
        try {
            jdbc.update("INSERT INTO users(username,password) VALUES(?,?)", username, stored);
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    public boolean hasUsers() {
        return !jdbc.queryForList("SELECT 1 FROM users LIMIT 1").isEmpty();
    }

    public boolean login(String username, String password) {
        List<String> found = jdbc.queryForList("SELECT password FROM users WHERE username=?", String.class, username);
        if (found.isEmpty()) return false;
        String[] parts = found.get(0).split(":");
        return hash(password, Base64.getDecoder().decode(parts[0])).equals(parts[1]);
    }

    private String hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 100000, 256);
            byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(key);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException(e);
        }
    }
}
