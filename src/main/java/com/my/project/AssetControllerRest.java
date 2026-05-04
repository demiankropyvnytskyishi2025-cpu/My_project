package com.my.project;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments/{departmentName}/assets")
@Tag(name = "Assets", description = "API для управління активами в відділі")
public class AssetControllerRest {

    private final Man_read reader;
    private final Factory factory;

    public AssetControllerRest(Man_read reader, Factory factory) {
        this.reader = reader;
        this.factory = factory;
    }

    @GetMapping
    @Operation(summary = "Отримати всі активи відділу")
    public ResponseEntity<List<String>> getAssets(@PathVariable String departmentName) {
        List<String> units = reader.get_department_units(departmentName);
        if (units.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(units);
    }

    @PostMapping("/workers")
    @Operation(summary = "Додати працівника")
    public ResponseEntity<String> addWorker(@PathVariable String departmentName, @RequestBody Data data) {
        if (factory.add_unit(departmentName, 1, data)) {
            return ResponseEntity.ok("Worker added");
        }
        return ResponseEntity.badRequest().body("Failed to add worker");
    }

    @PostMapping("/machines")
    @Operation(summary = "Додати машину")
    public ResponseEntity<String> addMachine(@PathVariable String departmentName, @RequestBody Data data) {
        if (factory.add_unit(departmentName, 2, data)) {
            return ResponseEntity.ok("Machine added");
        }
        return ResponseEntity.badRequest().body("Failed to add machine");
    }

    @PutMapping("/{index}/upgrade")
    @Operation(summary = "Оновити актив")
    public ResponseEntity<String> upgradeAsset(@PathVariable String departmentName, @PathVariable int index) {
        if (factory.upgrade_unit(departmentName, index)) {
            return ResponseEntity.ok("Asset upgraded");
        }
        return ResponseEntity.badRequest().body("Failed to upgrade asset");
    }

    @PostMapping("/{index}/move")
    @Operation(summary = "Перемістити актив до іншого відділу")
    public ResponseEntity<String> moveAsset(@PathVariable String departmentName, @PathVariable int index, @RequestParam String destDepartment) {
        if (factory.move_unit(departmentName, index, destDepartment)) {
            return ResponseEntity.ok("Asset moved");
        }
        return ResponseEntity.badRequest().body("Failed to move asset");
    }

    @DeleteMapping("/{index}")
    @Operation(summary = "Видалити актив")
    public ResponseEntity<String> removeAsset(@PathVariable String departmentName, @PathVariable int index) {
        if (factory.remove_unit(departmentName, index)) {
            return ResponseEntity.ok("Asset removed");
        }
        return ResponseEntity.badRequest().body("Failed to remove asset");
    }
}
