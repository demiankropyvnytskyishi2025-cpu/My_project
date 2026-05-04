package com.my.project;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManReaderTest {

    @Test
    void readsDepartmentDataAndStatistics() {
        Management management = new Management();
        Department department = department("IT", 100, 500);
        department.get_ls().add(worker("Bob", 80, 20));
        department.get_ls().add(machine("M1", 40, 10));
        management.get_list_to_change().add(department);

        Man_reader reader = new Man_reader(management);

        assertEquals(department, reader.search("it"));
        assertEquals(100, reader.get_dep_prod("IT"));
        assertEquals(500, reader.get_dep_sal("IT"));
        assertEquals("Department: IT | Needs: 100 | Real Profit: 470$", reader.get_department_statistics("IT"));
        assertEquals(2, reader.get_department_units("IT").size());
        assertEquals(1, reader.get_departments_statistics().size());
    }

    @Test
    void returnsEmptyValuesForMissingDepartment() {
        Man_reader reader = new Man_reader(new Management());

        assertNull(reader.search("none"));
        assertEquals(-1, reader.get_dep_prod("none"));
        assertEquals(-1, reader.get_dep_sal("none"));
        assertNull(reader.get_department_statistics("none"));
        assertEquals(List.of(), reader.get_department_units("none"));
        assertTrue(reader.get_departments_statistics().isEmpty());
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
