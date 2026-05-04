package com.my.project;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

@Component
public class Management implements Man_Read_only, Man_Changer {


    private final List<Department> list = new ArrayList<>();
    public List<Department> get_list_to_read(){
        return Collections.unmodifiableList(list);
    }

    public List<Department> get_list_to_change() {
        return list;
    }




}
