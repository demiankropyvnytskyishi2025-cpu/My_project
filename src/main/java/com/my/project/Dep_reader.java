package com.my.project;

public interface Dep_reader {
    Linked_List<Asset> get_ls_safe();
    int get_productivity_needs();
    int get_profit();
    default  int count_maintenance_cost(){
        int count = 0;
        for (Asset t : get_ls_safe()) {
            count+=t.get_money_need();
        }
        return count;
    }
    default boolean is_filled(){
        int count = 0;
        for (Asset t : get_ls_safe()) {
            count+=t.get_productivity();
        }
        return count >= get_productivity_needs();
    }
    String get_name();
}
