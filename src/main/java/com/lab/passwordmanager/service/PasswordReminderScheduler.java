package com.lab.passwordmanager.service;

import com.lab.passwordmanager.model.Password;
import com.lab.passwordmanager.repository.PasswordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PasswordReminderScheduler {

    private static final Logger logger = LoggerFactory.getLogger(PasswordReminderScheduler.class);
    private final PasswordRepository repository;

    public PasswordReminderScheduler(PasswordRepository repository) {
        this.repository = repository;
    }

    // Запуск перевірки кожні 30 секунд
    @Scheduled(fixedRate = 30000)
    public void checkExpiredPasswords() {
        List<Password> allPasswords = repository.findAll();

        // вважаємо застарілими паролі, яким більше 1 хвилини
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(1);

        for (Password p : allPasswords) {
            if (p.getLastUpdated() != null && p.getLastUpdated().isBefore(threshold)) {
                logger.warn("⚠️ УВАГА! Пароль для сервісу '{}' (логін: {}) застарів. Рекомендується змінити!",
                        p.getService(), p.getUsername());
            }
        }
    }
}