package com.my.project;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AssetRepository {

    private final JdbcTemplate jdbcTemplate;
    private final DepartmentRepository departmentRepository;

    public AssetRepository(JdbcTemplate jdbcTemplate, DepartmentRepository departmentRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.departmentRepository = departmentRepository;
    }

    public boolean save(String departmentName, String type, Data data) {
        Optional<DepartmentRow> department = departmentRepository.findByName(departmentName);
        if (department.isEmpty()) {
            return false;
        }

        jdbcTemplate.update(
                "INSERT INTO assets (department_id, type, name, productivity, money_need) VALUES (?, ?, ?, ?, ?)",
                department.get().id(), type, data.name(), data.prod(), data.money()
        );
        return true;
    }

    public List<AssetRow> findByDepartmentName(String departmentName) {
        return jdbcTemplate.query(
                """
                SELECT a.id, a.department_id, a.type, a.name, a.productivity, a.money_need
                FROM assets a
                JOIN departments d ON d.id = a.department_id
                WHERE LOWER(d.name) = LOWER(?)
                ORDER BY a.id
                """,
                (rs, rowNum) -> new AssetRow(
                        rs.getInt("id"),
                        rs.getInt("department_id"),
                        rs.getString("type"),
                        rs.getString("name"),
                        rs.getInt("productivity"),
                        rs.getInt("money_need")
                ),
                departmentName
        );
    }

    public List<Object[]> findAllForTable() {
        return jdbcTemplate.query(
                """
                SELECT a.id, d.name AS department_name, a.type, a.name, a.productivity, a.money_need
                FROM assets a
                JOIN departments d ON d.id = a.department_id
                ORDER BY a.id
                """,
                (rs, rowNum) -> new Object[]{
                        rs.getInt("id"),
                        rs.getString("department_name"),
                        rs.getString("type"),
                        rs.getString("name"),
                        rs.getInt("productivity"),
                        rs.getInt("money_need")
                }
        );
    }

    public boolean moveToDepartment(int assetId, String destinationDepartmentName) {
        Optional<DepartmentRow> destination = departmentRepository.findByName(destinationDepartmentName);
        if (destination.isEmpty()) {
            return false;
        }

        return jdbcTemplate.update(
                "UPDATE assets SET department_id = ? WHERE id = ?",
                destination.get().id(), assetId
        ) > 0;
    }

    public boolean moveToDepartment(String sourceDepartmentName, int index, String destinationDepartmentName) {
        Integer assetId = findIdByDepartmentIndex(sourceDepartmentName, index);
        if (assetId == null) {
            return false;
        }
        return moveToDepartment(assetId, destinationDepartmentName);
    }

    public boolean updateStats(int assetId, int productivity, int moneyNeed) {
        return jdbcTemplate.update(
                "UPDATE assets SET productivity = ?, money_need = ? WHERE id = ?",
                productivity, moneyNeed, assetId
        ) > 0;
    }

    public boolean updateStats(String departmentName, int index, int productivity, int moneyNeed) {
        Integer assetId = findIdByDepartmentIndex(departmentName, index);
        if (assetId == null) {
            return false;
        }
        return updateStats(assetId, productivity, moneyNeed);
    }

    public boolean deleteById(int assetId) {
        return jdbcTemplate.update("DELETE FROM assets WHERE id = ?", assetId) > 0;
    }

    public boolean deleteByDepartmentIndex(String departmentName, int index) {
        Integer assetId = findIdByDepartmentIndex(departmentName, index);
        if (assetId == null) {
            return false;
        }
        return deleteById(assetId);
    }

    private Integer findIdByDepartmentIndex(String departmentName, int index) {
        List<AssetRow> assets = findByDepartmentName(departmentName);
        if (index < 0 || index >= assets.size()) {
            return null;
        }
        return assets.get(index).id();
    }
}
