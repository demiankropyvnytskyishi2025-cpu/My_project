package com.my.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryTest {

    private DepartmentRepository departmentRepository;
    private AssetRepository assetRepository;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:test_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        new DatabaseInitializer(jdbcTemplate);
        departmentRepository = new DepartmentRepository(jdbcTemplate);
        assetRepository = new AssetRepository(jdbcTemplate, departmentRepository);
    }

    @Test
    void departmentRepositorySavesFindsUpdatesAndDeletes() {
        assertTrue(departmentRepository.save(new Data("IT", 100, 500)));
        assertFalse(departmentRepository.save(new Data("IT", 200, 700)));

        DepartmentRow row = departmentRepository.findByName("it").orElseThrow();
        assertEquals("IT", row.name());
        assertEquals(1, departmentRepository.findAll().size());

        assertTrue(departmentRepository.updateProductivityNeeds("IT", 150));
        assertTrue(departmentRepository.updateProfit("IT", 800));
        DepartmentRow updated = departmentRepository.findByName("IT").orElseThrow();
        assertEquals(150, updated.productivityNeeds());
        assertEquals(800, updated.profit());

        assertTrue(departmentRepository.deleteByName("IT"));
        assertTrue(departmentRepository.findAll().isEmpty());
    }

    @Test
    void assetRepositorySavesUpdatesMovesAndDeletesByIndex() {
        departmentRepository.save(new Data("IT", 100, 500));
        departmentRepository.save(new Data("HR", 100, 500));

        assertTrue(assetRepository.save("IT", "WORKER", new Data("Bob", 100, 50)));
        assertTrue(assetRepository.save("IT", "MACHINE", new Data("M1", 60, 30)));
        assertFalse(assetRepository.save("none", "WORKER", new Data("Bad", 1, 1)));

        List<AssetRow> assets = assetRepository.findByDepartmentName("IT");
        assertEquals(2, assets.size());
        assertEquals("Bob", assets.get(0).name());

        assertTrue(assetRepository.updateStats("IT", 0, 140, 60));
        assertEquals(140, assetRepository.findByDepartmentName("IT").get(0).productivity());

        assertTrue(assetRepository.moveToDepartment("IT", 1, "HR"));
        assertEquals(1, assetRepository.findByDepartmentName("IT").size());
        assertEquals(1, assetRepository.findByDepartmentName("HR").size());

        assertTrue(assetRepository.deleteByDepartmentIndex("IT", 0));
        assertTrue(assetRepository.findByDepartmentName("IT").isEmpty());
        assertFalse(assetRepository.deleteByDepartmentIndex("IT", 0));
        assertFalse(assetRepository.updateStats("IT", 0, 1, 1));
        assertFalse(assetRepository.moveToDepartment("IT", 0, "HR"));
    }

    @Test
    void findAllForTableReturnsJoinedRows() {
        departmentRepository.save(new Data("IT", 100, 500));
        assetRepository.save("IT", "WORKER", new Data("Bob", 100, 50));

        Object[] row = assetRepository.findAllForTable().get(0);

        assertEquals("IT", row[1]);
        assertEquals("WORKER", row[2]);
        assertEquals("Bob", row[3]);
    }
}
