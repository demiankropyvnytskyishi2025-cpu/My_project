package com.my.project;

public interface Factory {


    boolean add_unit(String depa, int type, Data data);

    boolean upgrade_unit(String depa,int index);
    boolean move_unit(String sourceName, int index, String destName);

    boolean remove_unit(String depa,int index);
}
