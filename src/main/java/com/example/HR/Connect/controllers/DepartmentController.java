package com.example.HR.Connect.controllers;

import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Department;
import com.example.HR.Connect.models.DepartmentRequest;
import com.example.HR.Connect.service.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    // GET /api/departments
    @GetMapping
    public List<Department> getAll() {
        return service.getAll();
    }

    // GET /api/departments/1
    @GetMapping("/{id}")
    public ResponseEntity<Department> getById(@PathVariable Long id) {
        Department d = service.getById(id);
        if (d == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(d);
    }

    // GET /api/departments/company/1   → أقسام الشركة رقم 1
    @GetMapping("/company/{companyId}")
    public List<Department> getByCompany(@PathVariable Long companyId) {
        return service.getByCompany(companyId);
    }

    // GET /api/departments/search?name=hr
    @GetMapping("/search")
    public List<Department> search(@RequestParam String name) {
        return service.searchByName(name);
    }

    // POST /api/departments
    @PostMapping
    public ResponseEntity<Department> create(@RequestBody DepartmentRequest request) {
        Department created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/departments/1
    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody DepartmentRequest request) {
        boolean ok = service.update(id, request);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No department with that id.");
        return ResponseEntity.ok("Updated.");
    }

    // DELETE /api/departments/1
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        boolean ok = service.delete(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No department with that id.");
        return ResponseEntity.ok("Deleted.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> dbError(DataAccessException e) {
        return ResponseEntity.status(500).body(Map.of("error", "Database error: " + e.getMessage()));
    }
}