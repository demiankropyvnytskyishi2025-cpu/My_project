package com.my.project;

import org.springframework.stereotype.Component;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

@Component
public class MainWindow {

    private final Man_read reader;
    private final Man_Control changer;
    private final Factory factory;
    private final DatabaseViewer databaseViewer;
    private final Man_Read_only management;

    private final DefaultListModel<String> departmentsModel = new DefaultListModel<>();
    private final DefaultListModel<String> unitsModel = new DefaultListModel<>();
    private JList<String> departmentsList;
    private JList<String> unitsList;
    private JTextArea statisticsArea;

    public MainWindow(Man_read reader, Man_Control changer, Factory factory, DatabaseViewer databaseViewer, Man_Read_only management) {
        this.reader = reader;
        this.changer = changer;
        this.factory = factory;
        this.databaseViewer = databaseViewer;
        this.management = management;
    }

    public void show() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = buildFrame();
            refreshDepartments();
            askInitialDepartmentsIfEmpty(frame);
            frame.setVisible(true);
        });
    }

    private JFrame buildFrame() {
        JFrame frame = new JFrame("Production Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 620);
        frame.setLocationRelativeTo(null);

        departmentsList = new JList<>(departmentsModel);
        departmentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        departmentsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshSelectedDepartment();
            }
        });

        unitsList = new JList<>(unitsModel);
        unitsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        statisticsArea = new JTextArea();
        statisticsArea.setEditable(false);
        statisticsArea.setLineWrap(true);
        statisticsArea.setWrapStyleWord(true);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(buildToolbar(frame), BorderLayout.NORTH);
        content.add(buildListsPanel(), BorderLayout.CENTER);
        content.add(new JScrollPane(statisticsArea), BorderLayout.SOUTH);

        frame.setContentPane(content);
        return frame;
    }

    private JPanel buildToolbar(JFrame frame) {
        JPanel panel = new JPanel(new GridLayout(2, 5, 6, 6));

        JButton addDepartment = new JButton("Add Department");
        addDepartment.addActionListener(e -> addDepartment(frame));

        JButton removeDepartment = new JButton("Remove Department");
        removeDepartment.addActionListener(e -> removeDepartment(frame));

        JButton editDepartment = new JButton("Edit Department");
        editDepartment.addActionListener(e -> editDepartment(frame));

        JButton addWorker = new JButton("Add Worker");
        addWorker.addActionListener(e -> addAsset(frame, 1));

        JButton addMachine = new JButton("Add Machine");
        addMachine.addActionListener(e -> addAsset(frame, 2));

        JButton removeUnit = new JButton("Remove Unit");
        removeUnit.addActionListener(e -> removeUnit(frame));

        JButton moveUnit = new JButton("Move Unit");
        moveUnit.addActionListener(e -> moveUnit(frame));

        JButton upgradeUnit = new JButton("Upgrade Unit");
        upgradeUnit.addActionListener(e -> upgradeUnit(frame));

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshDepartments());

        JButton database = new JButton("Database");
        database.addActionListener(e -> databaseViewer.show());

        panel.add(addDepartment);
        panel.add(removeDepartment);
        panel.add(editDepartment);
        panel.add(addWorker);
        panel.add(addMachine);
        panel.add(removeUnit);
        panel.add(moveUnit);
        panel.add(upgradeUnit);
        panel.add(refresh);
        panel.add(database);

        return panel;
    }

    private JPanel buildListsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 8, 8));
        panel.add(wrap("Departments", departmentsList));
        panel.add(wrap("Units", unitsList));
        return panel;
    }

    private JScrollPane wrap(String title, JList<String> list) {
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(BorderFactory.createTitledBorder(title));
        return scrollPane;
    }

    private void askInitialDepartmentsIfEmpty(JFrame frame) {
        if (!management.get_list_to_read().isEmpty()) {
            return;
        }

        Integer count = askInt(frame, "Initial departments", "Enter the initial amount of Departments:", 1);
        if (count == null) {
            return;
        }

        for (int i = 0; i < count; i++) {
            Data data = askData(frame, "Department " + (i + 1), "Name", "Productivity needs", "Profit");
            if (data != null) {
                changer.add_department(data);
            }
        }
        refreshDepartments();
    }

    private void addDepartment(JFrame frame) {
        Data data = askData(frame, "Add Department", "Name", "Productivity needs", "Profit");
        if (data == null) {
            return;
        }
        changer.add_department(data);
        refreshDepartments();
    }

    private void removeDepartment(JFrame frame) {
        String department = selectedDepartment();
        if (department == null) {
            showMessage(frame, "Choose a department first.");
            return;
        }
        if (confirm(frame, "Remove department " + department + "?")) {
            changer.remove_department(department);
            refreshDepartments();
        }
    }

    private void editDepartment(JFrame frame) {
        String department = selectedDepartment();
        if (department == null) {
            showMessage(frame, "Choose a department first.");
            return;
        }

        Integer productivity = askInt(frame, "Edit Department", "Productivity needs:", reader.get_dep_prod(department));
        if (productivity == null) {
            return;
        }
        Integer profit = askInt(frame, "Edit Department", "Profit:", reader.get_dep_sal(department));
        if (profit == null) {
            return;
        }

        changer.set_dep_prod(department, productivity);
        changer.set_dep_sal(department, profit);
        refreshSelectedDepartment();
    }

    private void addAsset(JFrame frame, int type) {
        String department = selectedDepartment();
        if (department == null) {
            showMessage(frame, "Choose a department first.");
            return;
        }

        String title = type == 1 ? "Add Worker" : "Add Machine";
        Data data = askData(frame, title, "Name", "Productivity", "Maintenance cost");
        if (data == null) {
            return;
        }

        if (!factory.add_unit(department, type, data)) {
            showMessage(frame, "Action denied.");
        }
        refreshSelectedDepartment();
    }

    private void removeUnit(JFrame frame) {
        String department = selectedDepartment();
        int index = unitsList.getSelectedIndex();
        if (department == null || index < 0) {
            showMessage(frame, "Choose a department and unit first.");
            return;
        }

        if (confirm(frame, "Remove selected unit?")) {
            if (!factory.remove_unit(department, index)) {
                showMessage(frame, "Action denied.");
            }
            refreshSelectedDepartment();
        }
    }

    private void moveUnit(JFrame frame) {
        String source = selectedDepartment();
        int index = unitsList.getSelectedIndex();
        if (source == null || index < 0) {
            showMessage(frame, "Choose a department and unit first.");
            return;
        }

        JComboBox<String> destinations = new JComboBox<>();
        for (Department department : management.get_list_to_read()) {
            if (!department.get_name().equalsIgnoreCase(source)) {
                destinations.addItem(department.get_name());
            }
        }

        if (destinations.getItemCount() == 0) {
            showMessage(frame, "No destination departments.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(frame, destinations, "Move Unit", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String destination = (String) destinations.getSelectedItem();
        if (!factory.move_unit(source, index, destination)) {
            showMessage(frame, "Action denied.");
        }
        refreshDepartments();
        selectDepartment(source);
    }

    private void upgradeUnit(JFrame frame) {
        String department = selectedDepartment();
        int index = unitsList.getSelectedIndex();
        if (department == null || index < 0) {
            showMessage(frame, "Choose a department and unit first.");
            return;
        }

        if (!factory.upgrade_unit(department, index)) {
            showMessage(frame, "Action denied.");
        }
        refreshSelectedDepartment();
    }

    private Data askData(JFrame frame, String title, String nameLabel, String productivityLabel, String moneyLabel) {
        JTextField name = new JTextField();
        JTextField productivity = new JTextField();
        JTextField money = new JTextField();

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        addField(panel, constraints, 0, nameLabel, name);
        addField(panel, constraints, 1, productivityLabel, productivity);
        addField(panel, constraints, 2, moneyLabel, money);

        int result = JOptionPane.showConfirmDialog(frame, panel, title, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        try {
            String value = name.getText().trim();
            if (value.isEmpty()) {
                showMessage(frame, "Name cannot be empty.");
                return null;
            }
            return new Data(value, Integer.parseInt(productivity.getText().trim()), Integer.parseInt(money.getText().trim()));
        } catch (NumberFormatException e) {
            showMessage(frame, "Enter valid numbers.");
            return null;
        }
    }

    private void addField(JPanel panel, GridBagConstraints constraints, int row, String label, JTextField field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        panel.add(new JLabel(label), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        panel.add(field, constraints);
    }

    private Integer askInt(JFrame frame, String title, String message, int min) {
        while (true) {
            String input = JOptionPane.showInputDialog(frame, message, title, JOptionPane.QUESTION_MESSAGE);
            if (input == null) {
                return null;
            }
            try {
                int value = Integer.parseInt(input.trim());
                if (value >= min) {
                    return value;
                }
                showMessage(frame, "Value must be at least " + min + ".");
            } catch (NumberFormatException e) {
                showMessage(frame, "Enter a valid number.");
            }
        }
    }

    private void refreshDepartments() {
        String selected = selectedDepartment();
        departmentsModel.clear();

        for (Department department : management.get_list_to_read()) {
            departmentsModel.addElement(department.get_name());
        }

        if (selected != null) {
            selectDepartment(selected);
        } else if (!departmentsModel.isEmpty()) {
            departmentsList.setSelectedIndex(0);
        } else {
            refreshSelectedDepartment();
        }
    }

    private void refreshSelectedDepartment() {
        unitsModel.clear();
        String department = selectedDepartment();
        if (department == null) {
            statisticsArea.setText("");
            return;
        }

        statisticsArea.setText(reader.get_department_statistics(department));
        List<String> units = reader.get_department_units(department);
        for (String unit : units) {
            unitsModel.addElement(unit);
        }
    }

    private void selectDepartment(String name) {
        for (int i = 0; i < departmentsModel.size(); i++) {
            if (departmentsModel.get(i).equalsIgnoreCase(name)) {
                departmentsList.setSelectedIndex(i);
                return;
            }
        }
        if (!departmentsModel.isEmpty()) {
            departmentsList.setSelectedIndex(0);
        }
    }

    private String selectedDepartment() {
        return departmentsList == null ? null : departmentsList.getSelectedValue();
    }

    private boolean confirm(JFrame frame, String message) {
        return JOptionPane.showConfirmDialog(frame, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void showMessage(JFrame frame, String message) {
        JOptionPane.showMessageDialog(frame, message);
    }
}
