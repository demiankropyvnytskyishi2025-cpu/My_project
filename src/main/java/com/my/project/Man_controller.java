package com.my.project;
import org.springframework.stereotype.Service;
@Service
public class Man_controller implements Man_Control {
    Man_Changer c;
    DepartmentRepository departmentRepository;
    public Man_controller(Man_Changer c, DepartmentRepository departmentRepository){
        this.c=c;
        this.departmentRepository = departmentRepository;
    }
    public boolean set_dep_prod(String name,int prod){

        Dep_Changer dep = search(name);

        if (dep==null)return false;

        dep.set_productivity_needs(prod);

        return departmentRepository.updateProductivityNeeds(name, prod);

    }
    public boolean set_dep_sal(String name,int prod){

        Dep_Changer dep = search(name);

        if (dep==null)return false;

        dep.set_profit(prod);

        return departmentRepository.updateProfit(name, prod);

    }

    public Dep_Changer search(String name) {

        for (Dep_Changer dep : c.get_list_to_change()) {

            if (dep.get_name().equalsIgnoreCase(name)) return dep;

        }
        return null;
    }
    public void add_department(Data data) {
        Department.Builder builder =new Department.Builder();

        builder.set_name(data.name());
        builder.set_profit(data.money());
        builder.set_productivity_needs(data.prod());
        Department dep =builder.build();
        if (departmentRepository.save(data)) {
            c.get_list_to_change().add(dep);
        }
    }


    public boolean remove_department(String name){

        Dep_Changer dep =search(name);

        if(dep!=null){

            c.get_list_to_change().remove(dep);

            return departmentRepository.deleteByName(name);

        }

        return false;

    }

}
