package com.my.project;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Service
public class Man_reader implements Man_read {
    Man_Read_only r;
    public Man_reader(Man_Read_only r){
        this.r=r;
    }
    public Department search(String name) {

        for (Department dep : r.get_list_to_read()) {

            if (dep.get_name().equalsIgnoreCase(name)) return dep;

        }
        return null;
    }

    public int get_dep_sal(String name){

        Dep_reader dep = search(name);

        if (dep==null)return -1;

        return dep.get_profit();

    }
    public int get_dep_prod(String name){

        Dep_reader dep = search(name);

        if (dep==null)return -1;

        return dep.get_productivity_needs();

    }

    public List<String> get_departments_statistics() {
        List<String> stats = new ArrayList<>();
        for (Dep_reader d : r.get_list_to_read()) {
            int realProfit = (Main_Static_functions.bool_to_int(d.is_filled()) * d.get_profit()) - d.count_maintenance_cost();
            stats.add(String.format("Department: %s | Needs: %d | Real Profit: %d$",
                    d.get_name(), d.get_productivity_needs(), realProfit));
        }
        return stats;
    }
    public List<String> get_department_units(String name) {
        Dep_reader d= search(name);
        if (d==null)return new ArrayList<>();
        return d.get_ls_safe().toIndexedStrings();
    }
    public String get_department_statistics(String name) {

        Dep_reader d= search(name);
        if (d==null)return null;
        int realProfit = (Main_Static_functions.bool_to_int(d.is_filled()) * d.get_profit()) - d.count_maintenance_cost();
        return String.format("Department: %s | Needs: %d | Real Profit: %d$",
                d.get_name(), d.get_productivity_needs(), realProfit);
    }


}
