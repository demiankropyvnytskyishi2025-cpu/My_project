package com.my.project;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DepartmentTest {

    @Test
    void testDepartmentBuilderSuccess() {
        Department.Builder builder = new Department.Builder();
        builder.set_name("IT com.my.project.Department");
        builder.set_productivity_needs(100);
        builder.set_profit(5000);
        Department dep = builder.build();

        assertNotNull(dep);
        assertEquals("IT com.my.project.Department", dep.get_name());
        assertEquals(100, dep.get_productivity_needs());
        assertEquals(5000, dep.get_profit());
    }

    @Test
    void testDepartmentBuilderFailsOnEmptyName() {
        // Перевіряємо, чи викидається помилка, якщо не вказати назву
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            Department.Builder builder = new Department.Builder();
            builder.set_productivity_needs(50);
            builder.set_profit(100);
            builder.build();
        });

        assertEquals("Title is mandatory", exception.getMessage());
    }

    @Test
    void testDepartmentBuilderFailsOnNegativeStats() {
        // Перевіряємо захист від від'ємних значень
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            Department.Builder builder = new Department.Builder();
            builder.set_name("Finance");
            builder.set_productivity_needs(-10);
            builder.set_profit(100);
            builder.build();
        });

        assertEquals("Stats must be positive", exception.getMessage());
    }
}
