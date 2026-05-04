package com.my.project;

import org.springframework.stereotype.Component;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

@Component
public class DatabaseViewer {

    private final DepartmentRepository departmentRepository;
    private final AssetRepository assetRepository;

    public DatabaseViewer(DepartmentRepository departmentRepository, AssetRepository assetRepository) {
        this.departmentRepository = departmentRepository;
        this.assetRepository = assetRepository;
    }

    public void show() {
        SwingUtilities.invokeLater(this::openWindow);
    }

    private void openWindow() {
        JFrame frame = new JFrame("Database tables");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(850, 500);
        frame.setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        JTable departmentsTable = new JTable();
        JTable assetsTable = new JTable();

        refresh(departmentsTable, assetsTable);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refresh(departmentsTable, assetsTable));

        JPanel content = new JPanel(new BorderLayout());
        tabs.addTab("Departments", new JScrollPane(departmentsTable));
        tabs.addTab("Assets", new JScrollPane(assetsTable));
        content.add(tabs, BorderLayout.CENTER);
        content.add(refreshButton, BorderLayout.SOUTH);

        frame.setContentPane(content);
        frame.setVisible(true);
    }

    private void refresh(JTable departmentsTable, JTable assetsTable) {
        DefaultTableModel departmentsModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Productivity needs", "Profit"},
                0
        );
        for (DepartmentRow department : departmentRepository.findAll()) {
            departmentsModel.addRow(new Object[]{
                    department.id(),
                    department.name(),
                    department.productivityNeeds(),
                    department.profit()
            });
        }
        departmentsTable.setModel(departmentsModel);

        DefaultTableModel assetsModel = new DefaultTableModel(
                new Object[]{"ID", "Department", "Type", "Name", "Productivity", "Money need"},
                0
        );
        for (Object[] row : assetRepository.findAllForTable()) {
            assetsModel.addRow(row);
        }
        assetsTable.setModel(assetsModel);
    }
}
