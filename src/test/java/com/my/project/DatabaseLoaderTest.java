package com.my.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseLoaderTest {

    private Management management;
    private DepartmentRepository departmentRepository;
    private AssetRepository assetRepository;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:loader_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        new DatabaseInitializer(jdbcTemplate);
        departmentRepository = new DepartmentRepository(jdbcTemplate);
        assetRepository = new AssetRepository(jdbcTemplate, departmentRepository);
        management = new Management();
    }

    @Test
    void loadsDepartmentsAndAssetsIntoManagement() {
        departmentRepository.save(new Data("IT", 100, 500));
        assetRepository.save("IT", "WORKER", new Data("Bob", 80, 20));
        assetRepository.save("IT", "MACHINE", new Data("M1", 40, 10));

        DatabaseLoader loader = new DatabaseLoader(management, departmentRepository, assetRepository);

        loader.load();

        assertEquals(1, management.get_list_to_read().size());
        Department department = management.get_list_to_read().get(0);
        assertEquals("IT", department.get_name());
        assertEquals(2, department.count(Asset.class));
        assertTrue(department.get_ls().get(0) instanceof Asset_Worker);
        assertTrue(department.get_ls().get(1) instanceof Asset_Machine);
    }

    @Test
    void doesNotLoadTwiceWhenManagementAlreadyHasData() {
        Department.Builder builder = new Department.Builder();
        builder.set_name("Existing");
        builder.set_productivity_needs(10);
        builder.set_profit(20);
        management.get_list_to_change().add(builder.build());
        departmentRepository.save(new Data("IT", 100, 500));

        DatabaseLoader loader = new DatabaseLoader(management, departmentRepository, assetRepository);

        loader.load();

        assertEquals(1, management.get_list_to_read().size());
        assertEquals("Existing", management.get_list_to_read().get(0).get_name());
    }
}
