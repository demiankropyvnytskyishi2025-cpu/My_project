package com.my.project;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DepartmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public DepartmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean save(Data data) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO departments (name, productivity_needs, profit) VALUES (?, ?, ?)",
                    data.name(), data.prod(), data.money()
            );
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    public List<DepartmentRow> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, productivity_needs, profit FROM departments ORDER BY name",
                (rs, rowNum) -> new DepartmentRow(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("productivity_needs"),
                        rs.getInt("profit")
                )
        );
    }

    public Optional<DepartmentRow> findByName(String name) {
        try {
            DepartmentRow row = jdbcTemplate.queryForObject(
                    "SELECT id, name, productivity_needs, profit FROM departments WHERE LOWER(name) = LOWER(?)",
                    (rs, rowNum) -> new DepartmentRow(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("productivity_needs"),
                            rs.getInt("profit")
                    ),
                    name
            );
            return Optional.ofNullable(row);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public boolean updateProductivityNeeds(String name, int productivityNeeds) {
        return jdbcTemplate.update(
                "UPDATE departments SET productivity_needs = ? WHERE LOWER(name) = LOWER(?)",
                productivityNeeds, name
        ) > 0;
    }

    public boolean updateProfit(String name, int profit) {
        return jdbcTemplate.update(
                "UPDATE departments SET profit = ? WHERE LOWER(name) = LOWER(?)",
                profit, name
        ) > 0;
    }

    public boolean deleteByName(String name) {
        return jdbcTemplate.update(
                "DELETE FROM departments WHERE LOWER(name) = LOWER(?)",
                name
        ) > 0;
    }
}
