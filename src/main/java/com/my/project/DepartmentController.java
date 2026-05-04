package com.my.project;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@Tag(name = "Departments", description = "API для управління відділами")
public class DepartmentController {

    private final Man_read reader;
    private final Man_Control controller;

    public DepartmentController(Man_read reader, Man_Control controller) {
        this.reader = reader;
        this.controller = controller;
    }

    @GetMapping
    @Operation(summary = "Отримати всі відділи")
    public ResponseEntity<List<String>> getAllDepartments() {
        return ResponseEntity.ok(reader.get_departments_statistics());
    }

    @GetMapping("/{name}")
    @Operation(summary = "Отримати статистику відділу за назвою")
    public ResponseEntity<String> getDepartment(@PathVariable String name) {
        String stats = reader.get_department_statistics(name);
        if (stats == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(stats);
    }

    @PostMapping
    @Operation(summary = "Додати новий відділ")
    public ResponseEntity<String> addDepartment(@RequestBody Data data) {
        controller.add_department(data);
        return ResponseEntity.ok("Department added");
    }

    @PutMapping("/{name}/productivity")
    @Operation(summary = "Оновити потреби в продуктивності")
    public ResponseEntity<String> updateProductivity(@PathVariable String name, @RequestParam int prod) {
        if (controller.set_dep_prod(name, prod)) {
            return ResponseEntity.ok("Productivity updated");
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{name}/profit")
    @Operation(summary = "Оновити прибуток")
    public ResponseEntity<String> updateProfit(@PathVariable String name, @RequestParam int profit) {
        if (controller.set_dep_sal(name, profit)) {
            return ResponseEntity.ok("Profit updated");
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{name}")
    @Operation(summary = "Видалити відділ")
    public ResponseEntity<String> deleteDepartment(@PathVariable String name) {
        if (controller.remove_department(name)) {
            return ResponseEntity.ok("Department removed");
        }
        return ResponseEntity.notFound().build();
    }
}
