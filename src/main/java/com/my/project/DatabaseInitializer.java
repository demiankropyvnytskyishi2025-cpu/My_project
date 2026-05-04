package com.my.project;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer {

    public DatabaseInitializer(JdbcTemplate jdbcTemplate) {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS departments (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE,
                    productivity_needs INT NOT NULL,
                    profit INT NOT NULL
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS assets (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    department_id INT NOT NULL,
                    type VARCHAR(20) NOT NULL,
                    name VARCHAR(100) NOT NULL,
                    productivity INT NOT NULL,
                    money_need INT NOT NULL,
                    CONSTRAINT fk_assets_department
                        FOREIGN KEY (department_id)
                        REFERENCES departments(id)
                        ON DELETE CASCADE
                )
                """);
    }
}
