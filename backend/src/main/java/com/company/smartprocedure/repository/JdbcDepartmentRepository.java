package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.Department;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Départements présents dans les documents et les comptes agents (base locale). */
@Repository
@Profile("!prod")
public class JdbcDepartmentRepository implements DepartmentRepository {

    private final JdbcTemplate jdbc;

    public JdbcDepartmentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Department> findAll() {
        return jdbc.query("""
                SELECT department FROM documents WHERE department IS NOT NULL AND department <> ''
                UNION
                SELECT department FROM users WHERE department IS NOT NULL AND department <> ''
                ORDER BY department""",
                (rs, row) -> new Department(rs.getString(1)));
    }
}
