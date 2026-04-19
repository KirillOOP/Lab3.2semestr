package com.lab.passwordmanager.service;

import com.lab.passwordmanager.dto.PasswordRequest;
import com.lab.passwordmanager.exception.PasswordNotFoundException;
import com.lab.passwordmanager.model.Password;
import com.lab.passwordmanager.repository.PasswordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Service-layer unit tests.
 * All dependencies are mocked — no Spring context is loaded.
 */
@ExtendWith(MockitoExtension.class)
class PasswordServiceTest {

    @Mock
    private PasswordRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordService service;

    @Test
    void shouldEncryptPasswordBeforeSaving() {
        PasswordRequest req = new PasswordRequest();
        req.setService("gmail");
        req.setUsername("user");
        req.setPassword("plaintext");

        when(passwordEncoder.encode("plaintext")).thenReturn("$2a$hashed");
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        Password result = service.save(req);

        assertNotEquals("plaintext", result.getPassword());
        assertEquals("$2a$hashed", result.getPassword());
        verify(passwordEncoder).encode("plaintext");
    }

    @Test
    void shouldThrowWhenPasswordNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PasswordNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void shouldDeleteById() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertDoesNotThrow(() -> service.delete(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentEntry() {
        when(repository.existsById(42L)).thenReturn(false);

        assertThrows(PasswordNotFoundException.class, () -> service.delete(42L));
    }
}
