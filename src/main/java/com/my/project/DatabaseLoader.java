package com.my.project;

import org.springframework.stereotype.Component;

@Component
public class DatabaseLoader {

    private final Man_Changer management;
    private final DepartmentRepository departmentRepository;
    private final AssetRepository assetRepository;

    public DatabaseLoader(Man_Changer management, DepartmentRepository departmentRepository, AssetRepository assetRepository) {
        this.management = management;
        this.departmentRepository = departmentRepository;
        this.assetRepository = assetRepository;
    }

    public void load() {
        if (!management.get_list_to_change().isEmpty()) {
            return;
        }

        for (DepartmentRow row : departmentRepository.findAll()) {
            Department department = buildDepartment(row);

            for (AssetRow assetRow : assetRepository.findByDepartmentName(row.name())) {
                Asset asset = buildAsset(assetRow);
                if (asset != null) {
                    department.get_ls().add(asset);
                }
            }

            management.get_list_to_change().add(department);
        }
    }

    private Department buildDepartment(DepartmentRow row) {
        Department.Builder builder = new Department.Builder();
        builder.set_name(row.name());
        builder.set_productivity_needs(row.productivityNeeds());
        builder.set_profit(row.profit());
        return builder.build();
    }

    private Asset buildAsset(AssetRow row) {
        if ("WORKER".equalsIgnoreCase(row.type())) {
            Asset_Worker.Builder builder = new Asset_Worker.Builder();
            builder.set_name(row.name());
            builder.set_productivity(row.productivity());
            builder.set_money_need(row.moneyNeed());
            Asset asset = builder.build();
            asset.set_upgrader(upgraded -> {
                upgraded.set_money_need((int) (upgraded.get_money_need() * 1.2));
                upgraded.set_productivity((int) (upgraded.get_productivity() * 1.4));
            });
            return asset;
        }

        if ("MACHINE".equalsIgnoreCase(row.type())) {
            Asset_Machine.Builder builder = new Asset_Machine.Builder();
            builder.set_name(row.name());
            builder.set_productivity(row.productivity());
            builder.set_money_need(row.moneyNeed());
            Asset asset = builder.build();
            asset.set_upgrader(upgraded -> {
                upgraded.set_money_need((int) (upgraded.get_money_need() * 1.05));
                upgraded.set_productivity((int) (upgraded.get_productivity() * 1.2));
            });
            return asset;
        }

        return null;
    }
}
