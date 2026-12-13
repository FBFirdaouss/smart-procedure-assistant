package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.Agent;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/** Comptes agents locaux (table users). Mots de passe hachés SHA-256 + sel. */
@Repository
@Profile("!prod")
public class JdbcAgentRepository implements AgentRepository {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final JdbcTemplate jdbc;

    public JdbcAgentRepository(JdbcTemplate jdbc) {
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

    private final RowMapper<Agent> mapper = (rs, row) -> new Agent(
            rs.getString("email"), rs.getString("name"), rs.getString("department"),
            rs.getString("role"), rs.getString("salt"), rs.getString("password_hash"));

    @Override
    public Optional<Agent> findByEmail(String email) {
        return jdbc.query("SELECT * FROM users WHERE email = ?", mapper, email.toLowerCase())
                .stream().findFirst();
    }

    @Override
    public List<Agent> findAll() {
        return jdbc.query("SELECT * FROM users ORDER BY department, name", mapper);
    }

    @Override
    public boolean exists() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        return n != null && n > 0;
    }

    @Override
    public void createUser(String email, String name, String department, String role, String password) {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        jdbc.update("INSERT INTO users (email, name, department, role, salt, password_hash) VALUES (?,?,?,?,?,?)",
                email.toLowerCase(), name, department, role, salt, hash(password, salt));
    }

    @Override
    public boolean checkPassword(Agent agent, String password) {
        return hash(password, agent.salt()).equals(agent.passwordHash());
    }

    @Override
    public void changePassword(Agent agent, String newPassword) {
        jdbc.update("UPDATE users SET password_hash = ? WHERE email = ?",
                hash(newPassword, agent.salt()), agent.email());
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
}
