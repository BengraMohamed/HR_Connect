package com.example.HR.Connect.controllers;

import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Company;
import com.example.HR.Connect.service.CompanyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService service;

    public CompanyController(CompanyService service) {
        this.service = service;
    }

    // GET /api/companies
    @GetMapping
    public List<Company> getAll() {
        return service.getAll();
    }

    // GET /api/companies/1
    @GetMapping("/{id}")
    public ResponseEntity<Company> getById(@PathVariable Long id) {
        Company c = service.getById(id);
        if (c == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(c);
    }

    // GET /api/companies/search?name=tech
    @GetMapping("/search")
    public List<Company> search(@RequestParam String name) {
        return service.searchByName(name);
    }

    // POST /api/companies
    @PostMapping
    public ResponseEntity<Company> create(@RequestBody Company company) {
        Company created = service.create(company);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/companies/1
    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Company company) {
        boolean ok = service.update(id, company);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No company with that id.");
        return ResponseEntity.ok("Updated.");
    }

    // DELETE /api/companies/1
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        boolean ok = service.delete(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No company with that id.");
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