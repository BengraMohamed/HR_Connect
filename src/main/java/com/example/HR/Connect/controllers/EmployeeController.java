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


    // POST /api/employees
    @PostMapping
    public ResponseEntity<String> add(@RequestBody EmployeeRequest req) {
        service.addEmployee(req.getName(), req.getAddress(), req.getPhoneNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body("Employee added.");
    }
    //  GET /api/employees
    @GetMapping
    public List<Employee> getAll() {
        return service.getAllEmployees();
    }

    //  GET /api/employees/5
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable int id) {
        Employee emp = service.getEmployeeById(id);
        if (emp == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(emp);
    }

    //  GET /api/employees/search?name=Ahmed
    @GetMapping("/search")
    public List<Employee> searchByName(@RequestParam String name) {
        return service.searchEmployeeByName(name);
    }

    //PUT /api/employees/5
    @PutMapping("/{id}")
    public ResponseEntity<String> updateName(@PathVariable int id,
                                             @RequestBody EmployeeRequest req) {
        boolean ok = service.updateEmployeeName(id, req.getName());
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No employee with that id.");
        return ResponseEntity.ok("Updated.");
    }

    // DELETE /api/employees/5
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable int id) {
        boolean ok = service.deleteEmployee(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No employee with that id.");
        return ResponseEntity.ok("Deleted.");
    }

    // error fach katkteb infos ghalta
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    //error dial database
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> dbError(DataAccessException e) {
        return ResponseEntity.status(500).body(Map.of("error", "Database error: " + e.getMessage()));
    }
}