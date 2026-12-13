package com.company.assistant.infrastructure.auth;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

/** Comptes agents locaux (table users). Mots de passe hachés SHA-256 + sel. */
@Repository
@Profile("!prod")
public class JdbcUserRepository {

    public record User(String email, String name, String department, String role,
                         String salt, String passwordHash) {
    }

    private final JdbcTemplate jdbc;
    private static final SecureRandom RANDOM = new SecureRandom();

    public JdbcUserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void init() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    email VARCHAR(200) PRIMARY KEY,
                    name VARCHAR(200),
                    department VARCHAR(200),
                    role VARCHAR(50),
                    salt VARCHAR(100),
                    password_hash VARCHAR(200)
                )""");
    }

    public Optional<User> findByEmail(String email) {
        return jdbc.query("SELECT * FROM users WHERE email = ?", (rs, row) -> new User(
                rs.getString("email"), rs.getString("name"), rs.getString("department"),
                rs.getString("role"), rs.getString("salt"), rs.getString("password_hash")),
                email.toLowerCase()).stream().findFirst();
    }

    public boolean exists() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        return n != null && n > 0;
    }

    public void createUser(String email, String name, String department, String role, String password) {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        jdbc.update("INSERT INTO users (email, name, department, role, salt, password_hash) VALUES (?,?,?,?,?,?)",
                email.toLowerCase(), name, department, role, salt, hash(password, salt));
    }

    public boolean checkPassword(User user, String password) {
        return hash(password, user.salt()).equals(user.passwordHash());
    }

    public void changePassword(User user, String newPassword) {
        jdbc.update("UPDATE users SET password_hash = ? WHERE email = ?",
                hash(newPassword, user.salt()), user.email());
    }

    public static String hash(String password, String salt) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            byte[] h = digest.digest((salt + ":" + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** À appeler par le seeder initial. */
    public static String newId() {
        return UUID.randomUUID().toString();
    }
}
