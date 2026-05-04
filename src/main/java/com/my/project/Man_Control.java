package com.my.project;

public interface Man_Control {
    boolean set_dep_prod(String name,int prod);
    boolean set_dep_sal(String name,int prod);
    void add_department(Data data);
    boolean remove_department(String name);
}
