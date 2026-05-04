package com.my.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssetControllerTest {

    private Management management;
    private Man_reader reader;
    private Asset_Controller controller;
    private FakeAssetRepository assetRepository;

    @BeforeEach
    void setUp() {
        management = new Management();
        reader = new Man_reader(management);
        assetRepository = new FakeAssetRepository();
        controller = new Asset_Controller(reader, assetRepository);
    }

    @Test
    void addsWorkerToMemoryAndDatabase() {
        Department department = department("IT", 100, 500);
        management.get_list_to_change().add(department);
        Data data = new Data("Bob", 80, 20);
        assetRepository.saveResult = true;

        assertTrue(controller.add_unit("IT", 1, data));

        assertEquals(1, department.count(Asset.class));
        assertEquals("Bob", department.get_ls().get(0).get_name());
        assertEquals("WORKER", assetRepository.savedType);
    }

    @Test
    void doesNotAddMachineWhenRulesFail() {
        Department department = department("IT", 100, 500);
        management.get_list_to_change().add(department);
        Data data = new Data("M1", 80, 20);

        assertFalse(controller.add_unit("IT", 2, data));

        assertEquals(0, department.count(Asset.class));
        assertEquals(0, assetRepository.saveCalls);
    }

    @Test
    void upgradesUnitAndUpdatesDatabase() {
        Department department = department("IT", 100, 500);
        Asset_Worker worker = worker("Bob", 100, 50);
        worker.set_upgrader(asset -> {
            asset.set_productivity((int) (asset.get_productivity() * 1.4));
            asset.set_money_need((int) (asset.get_money_need() * 1.2));
        });
        department.get_ls().add(worker);
        management.get_list_to_change().add(department);
        assetRepository.updateResult = true;

        assertTrue(controller.upgrade_unit("IT", 0));

        assertEquals(140, worker.get_productivity());
        assertEquals(60, worker.get_money_need());
        assertEquals(140, assetRepository.updatedProductivity);
        assertEquals(60, assetRepository.updatedMoneyNeed);
    }

    @Test
    void rejectsUpgradeWithBadIndex() {
        management.get_list_to_change().add(department("IT", 100, 500));

        assertFalse(controller.upgrade_unit("IT", 0));
        assertFalse(controller.upgrade_unit("none", 0));
    }

    @Test
    void movesUnitBetweenDepartments() {
        Department source = department("IT", 100, 500);
        source.get_ls().add(worker("Bob", 100, 50));
        Department destination = department("HR", 100, 500);
        management.get_list_to_change().add(source);
        management.get_list_to_change().add(destination);
        assetRepository.moveResult = true;

        assertTrue(controller.move_unit("IT", 0, "HR"));

        assertEquals(0, source.count(Asset.class));
        assertEquals(1, destination.count(Asset.class));
        assertEquals("HR", assetRepository.destinationDepartment);
    }

    @Test
    void removesUnitFromMemoryAndDatabase() {
        Department department = department("IT", 100, 500);
        department.get_ls().add(worker("Bob", 100, 50));
        management.get_list_to_change().add(department);
        assetRepository.deleteResult = true;

        assertTrue(controller.remove_unit("IT", 0));

        assertEquals(0, department.count(Asset.class));
    }

    @Test
    void rejectsInvalidMoveAndRemove() {
        Department department = department("IT", 100, 500);
        management.get_list_to_change().add(department);

        assertFalse(controller.move_unit("IT", 0, "none"));
        assertFalse(controller.move_unit("none", 0, "IT"));
        assertFalse(controller.remove_unit("IT", 0));
        assertFalse(controller.remove_unit("none", 0));
    }

    private Department department(String name, int needs, int profit) {
        Department.Builder builder = new Department.Builder();
        builder.set_name(name);
        builder.set_productivity_needs(needs);
        builder.set_profit(profit);
        return builder.build();
    }

    private Asset_Worker worker(String name, int productivity, int moneyNeed) {
        Asset_Worker.Builder builder = new Asset_Worker.Builder();
        builder.set_name(name);
        builder.set_productivity(productivity);
        builder.set_money_need(moneyNeed);
        return builder.build();
    }

    private static class FakeAssetRepository extends AssetRepository {
        boolean saveResult;
        boolean updateResult;
        boolean moveResult;
        boolean deleteResult;
        int saveCalls;
        String savedType;
        int updatedProductivity;
        int updatedMoneyNeed;
        String destinationDepartment;

        FakeAssetRepository() {
            super(null, null);
        }

        @Override
        public boolean save(String departmentName, String type, Data data) {
            saveCalls++;
            savedType = type;
            return saveResult;
        }

        @Override
        public boolean updateStats(String departmentName, int index, int productivity, int moneyNeed) {
            updatedProductivity = productivity;
            updatedMoneyNeed = moneyNeed;
            return updateResult;
        }

        @Override
        public boolean moveToDepartment(String sourceDepartmentName, int index, String destinationDepartmentName) {
            destinationDepartment = destinationDepartmentName;
            return moveResult;
        }

        @Override
        public boolean deleteByDepartmentIndex(String departmentName, int index) {
            return deleteResult;
        }
    }
}
