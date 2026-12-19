package ru.sfedu.corp.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.HistoryContent;
import ru.sfedu.corp.beans.HistoryStatus;
import ru.sfedu.corp.exception.AppException;

public class HistoryRepositoryTest {

    private HistoryRepository historyRepo;

    @BeforeEach
    void setUp() throws AppException {
        historyRepo = new HistoryRepository();
    }

    @AfterEach
    void tearDown() {
        if (historyRepo != null) {
            historyRepo.close();
        }
    }

    @Test
    @DisplayName("Позитивный тест: успешное сохранение истории в MongoDB")
    void testSaveHistorySuccess() {
        HistoryContent history = new HistoryContent(
                "User",
                "test_actor",
                "testMethod",
                "{\"id\": 1, \"login\": \"test_user\"}",
                HistoryStatus.SUCCESS
        );

        assertDoesNotThrow(() -> historyRepo.saveHistory(history),
                "Сохранение истории в MongoDB должно проходить успешно");
    }

    @Test
    @DisplayName("Позитивный тест: корректное закрытие репозитория (AutoCloseable)")
    void testCloseRepository() {
        assertDoesNotThrow(() -> historyRepo.close(),
                "Закрытие репозитория не должно вызывать исключений");
    }
}