package com.my.project;

public interface Dep_Changer extends Dep_reader {
    Linked_List<Asset> get_ls();
    void set_productivity_needs(int productivity_needs);
    void set_profit(int profit);
    default int count(Class<?> target) {
        int count = 0;
        for (Asset t : get_ls()) {
            if (target.isInstance(t)) {
                count++;
            }
        }
        return count;
    }

}
