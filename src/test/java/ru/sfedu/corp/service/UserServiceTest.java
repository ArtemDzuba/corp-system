package ru.sfedu.corp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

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
    void setUp() throws AppException {
        userDao = new AbstractUserDao() {};
        historyRepo = new HistoryRepository();
        userService = new UserService(userDao, historyRepo);
    }

    @AfterEach
    void tearDown() {
        if (historyRepo != null) {
            historyRepo.close();
        }
    }

    @Test
    @DisplayName("Позитивный тест: регистрация пользователя")
    void testRegisterUserSuccess() throws AppException {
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
        User user = new User();
        user.setFullName("Пользователь без логина");

        assertThrows(AppException.class, () -> userService.registerUser(user));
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