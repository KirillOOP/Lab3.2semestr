package com.lab.passwordmanager.service;

import com.lab.passwordmanager.dto.PasswordRequest;
import com.lab.passwordmanager.exception.PasswordNotFoundException;
import com.lab.passwordmanager.model.Password;
import com.lab.passwordmanager.repository.PasswordRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer — contains business logic.
 * Encapsulates password encryption and delegates persistence to PasswordRepository.
 */
@Service
public class PasswordService {

    private final PasswordRepository repository;
    private final PasswordEncoder passwordEncoder;

    public PasswordService(PasswordRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Return all saved password entries. */
    public List<Password> getAll() {
        return repository.findAll();
    }

    /** Return a single entry by id, throw 404-mapped exception if not found. */
    public Password getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new PasswordNotFoundException(id));
    }

    /**
     * Save a new entry.
     * The raw password is encrypted with BCrypt before persisting.
     */
    public Password save(PasswordRequest req) {
        Password entity = mapToEntity(req);
        entity.setPassword(passwordEncoder.encode(req.getPassword()));
        return repository.save(entity);
    }

    /**
     * Update an existing entry identified by id.
     * If the password field is changed the new value is re-encrypted.
     */
    public Password update(Long id, PasswordRequest req) {
        Password existing = getById(id);
        existing.setService(req.getService());
        existing.setUsername(req.getUsername());
        existing.setNotes(req.getNotes());

        // Re-encrypt only when a new plaintext password is provided
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        return repository.save(existing);
    }

    /** Delete an entry by id. */
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new PasswordNotFoundException(id);
        }
        repository.deleteById(id);
    }

    /** Find entries whose username contains the given string (case-insensitive). */
    public List<Password> searchByUsername(String username) {
        return repository.findByUsernameContainingIgnoreCase(username);
    }

    // -----------------------------------------------------------------------

    private Password mapToEntity(PasswordRequest req) {
        Password p = new Password();
        p.setService(req.getService());
        p.setUsername(req.getUsername());
        p.setNotes(req.getNotes());
        return p;
    }
}
