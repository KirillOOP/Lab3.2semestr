package com.lab.passwordmanager;

import com.lab.passwordmanager.model.Password;
import com.lab.passwordmanager.repository.PasswordRepository;
import com.lab.passwordmanager.service.PasswordReminderScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordReminderTest {

    @Mock
    private PasswordRepository repository;

    @InjectMocks
    private PasswordReminderScheduler scheduler;

    @Test
    void testDateUpdateAndExpirationCheck() {
        // 1. перевірка оновлення дати і створення "старого" пароля
        Password p = new Password("TestService", "testUser", "12345");
        LocalDateTime oldDate = LocalDateTime.now().minusMinutes(5);
        p.setLastUpdated(oldDate);

        // перевірка що дата успішно встановилася в минуле
        assertTrue(p.getLastUpdated().isBefore(LocalDateTime.now().minusMinutes(1)),
                "Дата має бути успішно оновлена на застарілу");

        // 2. повернення цього старого запису з бази даних
        when(repository.findAll()).thenReturn(List.of(p));

        // 3. запуск планувальник
        scheduler.checkExpiredPasswords();

        // 4. перевірка що планувальник дійсно звертався до бази за даними
        verify(repository).findAll();
    }
}