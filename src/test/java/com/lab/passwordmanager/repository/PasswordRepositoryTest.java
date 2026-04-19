package com.lab.passwordmanager.repository;

import com.lab.passwordmanager.model.Password;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Repository-layer integration tests.
 * Uses @DataJpaTest with an embedded H2 database.
 */
@DataJpaTest
class PasswordRepositoryTest {

    @Autowired
    private PasswordRepository repository;

    @Test
    void shouldSaveAndFindByService() {
        repository.save(new Password("gmail", "user@gmail.com", "hashed1"));

        Optional<Password> result = repository.findByService("gmail");

        assertTrue(result.isPresent());
        assertEquals("user@gmail.com", result.get().getUsername());
    }

    @Test
    void shouldFindByUsernameContaining() {
        repository.save(new Password("github", "john_doe", "hashed2"));
        repository.save(new Password("gitlab", "johanna", "hashed3"));
        repository.save(new Password("twitter", "nobody", "hashed4"));

        List<Password> results = repository.findByUsernameContainingIgnoreCase("john");

        assertEquals(2, results.size());
    }

    @Test
    void shouldReturnEmptyWhenServiceNotFound() {
        Optional<Password> result = repository.findByService("nonexistent");

        assertFalse(result.isPresent());
    }

    @Test
    void shouldDeleteEntry() {
        Password saved = repository.save(new Password("test", "u", "p"));
        repository.deleteById(saved.getId());

        assertFalse(repository.existsById(saved.getId()));
    }
}
