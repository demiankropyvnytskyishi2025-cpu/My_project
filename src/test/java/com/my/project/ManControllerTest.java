package com.my.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManControllerTest {

    private Management management;
    private Man_controller controller;
    private FakeDepartmentRepository departmentRepository;

    @BeforeEach
    void setUp() {
        management = new Management();
        departmentRepository = new FakeDepartmentRepository();
        controller = new Man_controller(management, departmentRepository);
    }

    @Test
    void addDepartmentOnlyWhenRepositorySaves() {
        departmentRepository.saveResult = true;

        controller.add_department(new Data("IT", 100, 500));

        departmentRepository.saveResult = false;
        controller.add_department(new Data("HR", 50, 200));

        assertEquals(1, management.get_list_to_read().size());
        assertEquals("IT", management.get_list_to_read().get(0).get_name());
    }

    @Test
    void updatesDepartmentAndRepository() {
        management.get_list_to_change().add(department("IT", 100, 500));
        departmentRepository.updateProductivityResult = true;
        departmentRepository.updateProfitResult = true;

        assertTrue(controller.set_dep_prod("IT", 200));
        assertTrue(controller.set_dep_sal("IT", 900));

        Department department = management.get_list_to_read().get(0);
        assertEquals(200, department.get_productivity_needs());
        assertEquals(900, department.get_profit());
    }

    @Test
    void doesNotUpdateMissingDepartment() {
        assertFalse(controller.set_dep_prod("none", 10));
        assertFalse(controller.set_dep_sal("none", 10));

        assertEquals(0, departmentRepository.updateProductivityCalls);
        assertEquals(0, departmentRepository.updateProfitCalls);
    }

    @Test
    void removesExistingDepartment() {
        management.get_list_to_change().add(department("IT", 100, 500));
        departmentRepository.deleteResult = true;

        assertTrue(controller.remove_department("IT"));
        assertTrue(management.get_list_to_read().isEmpty());
    }

    @Test
    void searchReturnsNullForMissingDepartment() {
        assertNull(controller.search("none"));
        assertFalse(controller.remove_department("none"));
    }

    private Department department(String name, int needs, int profit) {
        Department.Builder builder = new Department.Builder();
        builder.set_name(name);
        builder.set_productivity_needs(needs);
        builder.set_profit(profit);
        return builder.build();
    }

    private static class FakeDepartmentRepository extends DepartmentRepository {
        boolean saveResult;
        boolean updateProductivityResult;
        boolean updateProfitResult;
        boolean deleteResult;
        int updateProductivityCalls;
        int updateProfitCalls;

        FakeDepartmentRepository() {
            super(null);
        }

        @Override
        public boolean save(Data data) {
            return saveResult;
        }

        @Override
        public boolean updateProductivityNeeds(String name, int productivityNeeds) {
            updateProductivityCalls++;
            return updateProductivityResult;
        }

        @Override
        public boolean updateProfit(String name, int profit) {
            updateProfitCalls++;
            return updateProfitResult;
        }

        @Override
        public boolean deleteByName(String name) {
            return deleteResult;
        }
    }
}
