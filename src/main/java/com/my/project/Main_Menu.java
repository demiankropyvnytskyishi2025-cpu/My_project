package com.my.project;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Scanner;

@Component
public class Main_Menu {
    Scanner sc = new Scanner(System.in);
    Man_read reader;
    Factory factory;
    Man_Control changer;
    DatabaseViewer databaseViewer;
    @Autowired
    public Main_Menu(Man_read read, Factory factory, Man_Control changer, DatabaseViewer databaseViewer){
        this.changer=changer;
        this.factory=factory;
        this.reader=read;
        this.databaseViewer = databaseViewer;
    }
    public void menu() {
        System.out.println("Production Management System");
        if (reader.get_departments_statistics().isEmpty()) {
            System.out.println("Enter the initial amount of Departments:");
            int j;
            while(true){
                j = read_int();
                if(j>0)break;
                System.out.println("Must be at least 1");
            }

            for (int i = 0; i < j; i++) {
                changer.add_department(scanDepData());
            }
        }

        label:
        while (true) {
            System.out.printf("Choose an option %n || 0)Exit || 1)Add a Department || 2)Remove a department || 3)Update a Department ||4)See statistics||5)See all Departments ||6)Open database table %n");
            int choice = check_int(6);

            switch (choice) {
                case 0:
                    break label;
                case 1:
                    changer.add_department(scanDepData());
                    break;
                case 2:
                    System.out.println("Enter the name of department to remove:");

                    if (changer.remove_department(sc.next())) {
                        System.out.println("Department removed.");
                    } else {
                        System.out.println("Error: Department not found.");
                    }
                    break;
                case 3:
                    String dep;
                    System.out.println("Enter the name of department to update:");
                    do {
                        dep = sc.next();
                        if(reader.search(dep) == null) System.out.println("Department not found");
                    } while (reader.search(dep) == null);

                    update_department(dep);
                    break;
                case 4:

                    System.out.println("Enter the name of department to inspect:");
                    String depName = sc.next();
                    String statistics = reader.get_department_statistics(depName);
                    if (statistics == null) {
                        System.out.println("Department not found");
                        break;
                    }
                    System.out.println(statistics);
                    for (String unit : reader.get_department_units(depName)) {
                        System.out.println(unit);
                    }
                    break;

                case 5:
                    for (String s : reader.get_departments_statistics()) {
                        System.out.println(s);
                    }
                    break;
                case 6:
                    databaseViewer.show();
                    break;

            }
        }
        System.out.println("System closed.");
    }

    public void update_department(String name) {
        label:
        while (true) {
            System.out.println("\n--- Updating: Department " +name+ "---");
            System.out.println("0) Back");
            System.out.println("1) Add a Worker");
            System.out.println("2) Add a Machine");
            System.out.println("3) Remove a Unit");
            System.out.println("4) Move a Unit");
            System.out.println("5) Upgrade a Unit");
            System.out.println("6) Change productivity needs");
            System.out.println("7) Change profit");

            int choice = check_int(7);
            switch (choice) {
                case 0:
                    break label;
                case 1:

                    factory.add_unit(name, 1, scanAssetData());
                    break;
                case 2:

                    factory.add_unit(name, 2, scanAssetData());
                    break;
                case 3:
                    if(reader.search(name)==null){
                        System.out.println("Action denied: No such department found");
                        return;
                    }
                    int size= see_department(name);
                    if(size == 0)return;
                    System.out.println("Enter index to remove:");
                    int num = check_int(size-1);
                    if (factory.remove_unit(name,num)) {
                        System.out.println("Unit removed.");
                    } else {
                        System.out.println("Action denied: rules violation.");
                    }
                    break;
                case 4:
                    size= see_department(name);
                    if(size == 0)return;
                    System.out.println("Enter index to move:");
                    num = check_int(size-1);
                    System.out.println("Enter destination department");
                    if(factory.move_unit(name,num,sc.next())){
                        System.out.println("Moved Successfully");

                    }else{
                        System.out.println("Something went wrong");
                    }
                    break;
                case 5:
                    size= see_department(name);
                    if(size == 0)return;
                    System.out.println("Enter index to upgrade:");
                    factory.upgrade_unit(name, check_int(size-1));
                    break;
                case 6:
                    System.out.println("Current needs: " + reader.get_dep_prod(name));
                    System.out.println("Enter new value:");
                    changer.set_dep_prod(name, read_int());
                    System.out.println("Productivity needs updated.");
                    break;
                case 7:
                    System.out.println("Current profit: " + reader.get_dep_sal(name));
                    System.out.println("Enter new value:");
                    changer.set_dep_sal(name, read_int());
                    System.out.println("Profit updated.");
                    break;
            }
        }
    }





    public int see_department(String dep){
        var units = reader.get_department_units(dep);
        int size = units.size();
        for (String unit : units) {
            System.out.println(unit);
        }


        if (size == 0) {
            System.out.println("The department is empty/the name of the department is wrong");
            return 0;
        }
        return size;
    }

    private int read_int() {
        while (!sc.hasNextInt()) {
            System.out.println("Enter a number:");
            sc.next();
        }
        return sc.nextInt();
    }

    private int check_int(int max) {
        while (true) {
            int val = read_int();
            if (val <= max && val >= 0) return val;
            System.out.println("Index out of range. Max: " + max);
        }
    }

    private Data scanAssetData() {
        System.out.println("Enter name ");
        String name = sc.next();
        System.out.println("Enter productivity value:");
        int prod = read_int();
        System.out.println("Enter maintenance cost:");
        int cost = read_int();
        return new Data(name, prod, cost);
    }

    private Data scanDepData() {
        System.out.println("Enter the name of department:");
        String name = sc.next();
        System.out.println("Enter productivity needs");
        int prod = read_int();
        System.out.println("Enter outcome");
        int salary = read_int();

        return new Data(name, prod, salary);
    }
}
