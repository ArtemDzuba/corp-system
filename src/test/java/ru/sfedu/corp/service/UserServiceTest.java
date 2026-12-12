package ru.sfedu.corp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.HistoryStatus;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.dao.AbstractUserDao;
import ru.sfedu.corp.dao.HistoryRepository;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDateTime;

public class UserServiceTest {

    private UserService userService;
    private AbstractUserDao userDao;
    private HistoryRepository historyRepo;

    @BeforeEach
    void setUp() {
        userDao = new AbstractUserDao() {};
        // Для тестов можно использовать mock или реальный HistoryRepository
        // Если MongoDB не запущена, тесты упадут - это нормально
        try {
            historyRepo = new HistoryRepository();
        } catch (Exception e) {
            // Если MongoDB не доступна, пропускаем тесты с историей
            historyRepo = null;
        }

        if (historyRepo != null) {
            userService = new UserService(userDao, historyRepo);
        }
    }

    @Test
    @DisplayName("Позитивный тест: регистрация пользователя")
    void testRegisterUserSuccess() {
        if (historyRepo == null) return; // Пропускаем, если нет MongoDB

        User user = new User();
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());

        assertDoesNotThrow(() -> userService.registerUser(user));
        assertNotNull(user.getId());
    }

    @Test
    @DisplayName("Негативный тест: регистрация без логина")
    void testRegisterUserWithoutLogin() {
        if (historyRepo == null) return;

        User user = new User();
        user.setFullName("Пользователь без логина");

        assertThrows(Exception.class, () -> userService.registerUser(user));
    }

    @Test
    @DisplayName("Позитивный тест: поиск существующего пользователя")
    void testFindUserSuccess() throws AppException {
        User user = new User();
        user.setLogin("ivanov_ii");
        user.setFullName("Иванов Иван Иванович");
        userDao.addUser(user);

        User found = userService.findUser("ivanov_ii");
        assertEquals("Иванов Иван Иванович", found.getFullName());
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего пользователя")
    void testFindUserNotFound() {
        assertThrows(AppException.class, () -> userService.findUser("nonexistent"));
    }
}