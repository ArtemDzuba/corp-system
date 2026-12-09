package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;

public class UserDaoTest {

    private AbstractUserDao userDao;

    @BeforeEach
    void setUp() {
        // Создаём анонимный класс, т.к. AbstractUserDao абстрактный
        userDao = new AbstractUserDao() {};
    }

    @Test
    @DisplayName("Тест добавления пользователя (Create)")
    void testAddUser() {
        User user = new User();
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());

        assertDoesNotThrow(() -> userDao.addUser(user));
        assertNotNull(user.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Тест получения пользователя по ID (Read)")
    void testGetUserById() throws AppException {
        User user = new User();
        user.setLogin("test_user_2");
        user.setFullName("Второй Пользователь");
        userDao.addUser(user);

        User found = userDao.getUserById(user.getId());
        assertEquals("test_user_2", found.getLogin());
    }

    @Test
    @DisplayName("Тест получения всех пользователей (Read All)")
    void testGetAllUsers() throws AppException {
        User user1 = new User();
        user1.setLogin("user1");
        user1.setFullName("Пользователь 1");
        userDao.addUser(user1);

        User user2 = new User();
        user2.setLogin("user2");
        user2.setFullName("Пользователь 2");
        userDao.addUser(user2);

        List<User> allUsers = userDao.getAllUsers();
        assertEquals(2, allUsers.size());
    }

    @Test
    @DisplayName("Тест поиска пользователя по логину (Read)")
    void testFindUserByLogin() throws AppException {
        User user = new User();
        user.setLogin("ivanov_ii");
        user.setFullName("Иванов Иван Иванович");
        userDao.addUser(user);

        User found = userDao.findUserByLogin("ivanov_ii");
        assertEquals("Иванов Иван Иванович", found.getFullName());
    }

    @Test
    @DisplayName("Тест обновления пользователя (Update)")
    void testUpdateUser() throws AppException {
        User user = new User();
        user.setLogin("test_user_3");
        user.setFullName("Старое Имя");
        userDao.addUser(user);

        user.setFullName("Новое Имя");
        assertDoesNotThrow(() -> userDao.updateUser(user));

        User updated = userDao.getUserById(user.getId());
        assertEquals("Новое Имя", updated.getFullName());
    }

    @Test
    @DisplayName("Тест удаления пользователя (Delete)")
    void testDeleteUser() throws AppException {
        User user = new User();
        user.setLogin("test_user_4");
        user.setFullName("Пользователь для удаления");
        userDao.addUser(user);

        Integer userId = user.getId();
        assertDoesNotThrow(() -> userDao.deleteUser(userId));

        assertThrows(AppException.class, () -> userDao.getUserById(userId));
    }

    @Test
    @DisplayName("Тест обработки ошибки при поиске несуществующего пользователя")
    void testGetUserByIdNotFound() {
        assertThrows(AppException.class, () -> userDao.getUserById(999));
    }
}