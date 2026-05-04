package com.my.project;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssetTest {

    @Test
    void workerBuilderCreatesWorker() {
        Asset_Worker.Builder builder = new Asset_Worker.Builder();
        builder.set_name("Bob");
        builder.set_productivity(100);
        builder.set_money_need(25);

        Asset_Worker worker = builder.build();

        assertEquals("Bob", worker.get_name());
        assertEquals(100, worker.get_productivity());
        assertEquals(25, worker.get_money_need());
    }

    @Test
    void machineBuilderCreatesMachine() {
        Asset_Machine.Builder builder = new Asset_Machine.Builder();
        builder.set_name("M1");
        builder.set_productivity(70);
        builder.set_money_need(15);

        Asset_Machine machine = builder.build();

        assertEquals("M1", machine.get_name());
        assertEquals(70, machine.get_productivity());
        assertEquals(15, machine.get_money_need());
    }

    @Test
    void machineBuilderRejectsBadData() {
        Asset_Machine.Builder builder = new Asset_Machine.Builder();
        builder.set_name("");
        builder.set_productivity(10);
        builder.set_money_need(5);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void machineCanBeAddedOnlyWhenWorkersAreEnough() {
        Department department = department("Production", 100, 1000);

        assertFalse(machine("M1", 50, 10).can_be_added(department));

        department.get_ls().add(worker("Bob", 100, 25));

        assertTrue(machine("M1", 50, 10).can_be_added(department));
    }

    @Test
    void workerCannotBeRemovedIfMachineWouldOutnumberWorkers() {
        Department department = department("Production", 100, 1000);
        Asset_Worker worker = worker("Bob", 100, 25);

        department.get_ls().add(worker);
        department.get_ls().add(machine("M1", 50, 10));

        assertFalse(worker.can_be_removed(department));
        assertTrue(department.get_ls().get(1).can_be_removed(department));
    }

    @Test
    void upgradeChangesStatsWhenUpgraderIsSet() {
        Asset_Worker worker = worker("Bob", 100, 50);
        worker.set_upgrader(asset -> {
            asset.set_productivity(asset.get_productivity() + 10);
            asset.set_money_need(asset.get_money_need() + 5);
        });

        worker.upgrade();

        assertEquals(110, worker.get_productivity());
        assertEquals(55, worker.get_money_need());
    }

    @Test
    void compareToUsesEfficiencyThenName() {
        Asset_Worker better = worker("B", 100, 10);
        Asset_Worker worse = worker("A", 50, 10);
        Asset_Worker sameEfficiencyEarlierName = worker("A", 100, 10);

        assertTrue(better.compareTo(worse) < 0);
        assertTrue(sameEfficiencyEarlierName.compareTo(better) < 0);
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

    private Asset_Machine machine(String name, int productivity, int moneyNeed) {
        Asset_Machine.Builder builder = new Asset_Machine.Builder();
        builder.set_name(name);
        builder.set_productivity(productivity);
        builder.set_money_need(moneyNeed);
        return builder.build();
    }
}
