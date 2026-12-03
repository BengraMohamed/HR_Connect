package com.example.HR.Connect.controllers;

import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Application;
import com.example.HR.Connect.models.ApplicationRequest;
import com.example.HR.Connect.models.ApplicationStatusRequest;
import com.example.HR.Connect.service.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    // GET /api/applications
    @GetMapping
    public List<Application> getAll() {
        return service.getAll();
    }

    // GET /api/applications/1
    @GetMapping("/{id}")
    public ResponseEntity<Application> getById(@PathVariable Long id) {
        Application a = service.getById(id);
        if (a == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(a);
    }

    // POST /api/applications
    @PostMapping
    public ResponseEntity<Application> create(@RequestBody ApplicationRequest request) {
        Application created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/applications/1  (أرسل كل الحقول، المرشح والمنصب لا يتغيران)
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ApplicationRequest request) {
        Application updated = service.update(id, request);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No application with that id.");
        }
        return ResponseEntity.ok(updated);
    }

    // PUT /api/applications/1/status   body: {"status": "INTERVIEW"}
    @PutMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @RequestBody ApplicationStatusRequest request) {
        Application updated = service.changeStatus(id, request.getStatus());
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No application with that id.");
        }
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/applications/1
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        boolean ok = service.delete(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No application with that id.");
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