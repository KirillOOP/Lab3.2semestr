package com.lab.passwordmanager.controller;

import com.lab.passwordmanager.dto.PasswordRequest;
import com.lab.passwordmanager.model.Password;
import com.lab.passwordmanager.service.PasswordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller — handles all HTTP requests for /api/passwords.
 *
 * GET    /api/passwords              → list all entries
 * GET    /api/passwords/{id}         → get by id
 * GET    /api/passwords/search?q=... → search by username
 * POST   /api/passwords              → create new entry
 * PUT    /api/passwords/{id}         → update existing entry
 * DELETE /api/passwords/{id}         → delete entry
 */
@RestController
@RequestMapping("/api/passwords")
public class PasswordController {

    private final PasswordService service;

    public PasswordController(PasswordService service) {
        this.service = service;
    }

    @GetMapping
    public List<Password> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Password getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/search")
    public List<Password> search(@RequestParam String q) {
        return service.searchByUsername(q);
    }

    @PostMapping
    public ResponseEntity<Password> create(@Valid @RequestBody PasswordRequest request) {
        Password created = service.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Password update(@PathVariable Long id,
                           @Valid @RequestBody PasswordRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
