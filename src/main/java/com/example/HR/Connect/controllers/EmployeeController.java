package com.example.HR.Connect.controllers;

import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Employee;
import com.example.HR.Connect.models.EmployeeRequest;
import com.example.HR.Connect.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    // GET /api/employees
    @GetMapping
    public List<Employee> getAll() {
        return service.getAllEmployees();
    }

    // GET /api/employees/5
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable int id) {
        Employee emp = service.getEmployeeById(id);
        if (emp == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(emp);
    }

    // GET /api/employees/search?name=Ahmed
    @GetMapping("/search")
    public List<Employee> searchByName(@RequestParam String name) {
        return service.searchEmployeeByName(name);
    }

    // POST /api/employees
    @PostMapping
    public ResponseEntity<Employee> create(@RequestBody EmployeeRequest req) {
        Employee created = service.createEmployee(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/employees/5  (أرسل كل الحقول)
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @RequestBody EmployeeRequest req) {
        Employee updated = service.updateEmployee(id, req);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No employee with that id.");
        }
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/employees/5
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable int id) {
        boolean ok = service.deleteEmployee(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No employee with that id.");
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