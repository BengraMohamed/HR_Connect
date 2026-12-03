package com.example.HR.Connect.controllers;

import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Candidate;
import com.example.HR.Connect.models.CandidateRequest;
import com.example.HR.Connect.service.CandidateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    // GET /api/candidates
    @GetMapping
    public List<Candidate> getAll() {
        return service.getAll();
    }

    // GET /api/candidates/1
    @GetMapping("/{id}")
    public ResponseEntity<Candidate> getById(@PathVariable Long id) {
        Candidate c = service.getById(id);
        if (c == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(c);
    }

    // POST /api/candidates
    @PostMapping
    public ResponseEntity<Candidate> create(@RequestBody CandidateRequest request) {
        Candidate created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/candidates/1  (أرسل كل الحقول)
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CandidateRequest request) {
        Candidate updated = service.update(id, request);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No candidate with that id.");
        }
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/candidates/1
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        boolean ok = service.delete(id);
        if (!ok) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No candidate with that id.");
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