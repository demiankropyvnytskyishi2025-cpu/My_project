package com.my.project;

import java.util.List;

public interface Man_read {
    int get_dep_prod(String name);
    Department search(String name);
    int get_dep_sal(String name);
    List<String> get_departments_statistics();
    List<String> get_department_units(String name);
    String get_department_statistics(String name);
}
