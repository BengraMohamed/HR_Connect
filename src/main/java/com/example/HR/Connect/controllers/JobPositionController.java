package com.example.HR.Connect.controllers;

import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.JobPosition;
import com.example.HR.Connect.models.JobPositionRequest;
import com.example.HR.Connect.models.JobStatusRequest;
import com.example.HR.Connect.service.JobPositionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/job-positions")
public class JobPositionController {

    private final JobPositionService service;

    public JobPositionController(JobPositionService service) {
        this.service = service;
    }

    // GET /api/job-positions
    @GetMapping
    public List<JobPosition> getAll() {
        return service.getAll();
    }

    // GET /api/job-positions/1
    @GetMapping("/{id}")
    public ResponseEntity<JobPosition> getById(@PathVariable Long id) {
        JobPosition p = service.getById(id);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(p);
    }

    // POST /api/job-positions
    @PostMapping
    public ResponseEntity<JobPosition> create(@RequestBody JobPositionRequest request) {
        JobPosition created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/job-positions/1   (أرسل كل الحقول)
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody JobPositionRequest request) {
        JobPosition updated = service.update(id, request);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No job position with that id.");
        }
        return ResponseEntity.ok(updated);
    }

    // PUT /api/job-positions/1/status   body: {"status": "CLOSED"}
    @PutMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @RequestBody JobStatusRequest request) {
        JobPosition updated = service.changeStatus(id, request.getStatus());
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No job position with that id.");
        }
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/job-positions/1
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        boolean ok = service.delete(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No job position with that id.");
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