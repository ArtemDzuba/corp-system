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
        userDao = new AbstractUserDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление пользователя")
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
    @DisplayName("Позитивный тест: добавление нескольких пользователей")
    void testAddMultipleUsers() throws AppException {
        for (int i = 0; i < 5; i++) {
            User user = new User();
            user.setLogin("user_" + i);
            user.setFullName("Пользователь " + i);
            user.setRole(UserRole.EMPLOYEE);
            user.setStatus(UserStatus.ACTIVE);
            userDao.addUser(user);
        }

        List<User> allUsers = userDao.getAllUsers();
        assertEquals(5, allUsers.size());
    }

    @Test
    @DisplayName("Позитивный тест: получение пользователя по ID")
    void testGetUserById() throws AppException {
        User user = new User();
        user.setLogin("test_user_2");
        user.setFullName("Второй Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user);

        User found = userDao.getUserById(user.getId());
        assertEquals("test_user_2", found.getLogin());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех пользователей")
    void testGetAllUsers() throws AppException {
        User user1 = new User();
        user1.setLogin("user1");
        user1.setFullName("Пользователь 1");
        user1.setRole(UserRole.EMPLOYEE);
        user1.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user1);

        User user2 = new User();
        user2.setLogin("user2");
        user2.setFullName("Пользователь 2");
        user2.setRole(UserRole.MANAGER);
        user2.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user2);

        List<User> allUsers = userDao.getAllUsers();
        assertEquals(2, allUsers.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск пользователя по логину")
    void testFindUserByLogin() throws AppException {
        User user = new User();
        user.setLogin("ivanov_ii");
        user.setFullName("Иванов Иван Иванович");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user);

        User found = userDao.findUserByLogin("ivanov_ii");
        assertEquals("Иванов Иван Иванович", found.getFullName());
    }

    @Test
    @DisplayName("Позитивный тест: поиск пользователей по ФИО")
    void testFindUserByFullName() throws AppException {
        User user1 = new User();
        user1.setLogin("ivanov");
        user1.setFullName("Иванов Иван");
        user1.setRole(UserRole.EMPLOYEE);
        user1.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user1);

        User user2 = new User();
        user2.setLogin("petrov");
        user2.setFullName("Петров Петр");
        user2.setRole(UserRole.EMPLOYEE);
        user2.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user2);

        User user3 = new User();
        user3.setLogin("ivanova");
        user3.setFullName("Иванова Мария");
        user3.setRole(UserRole.EMPLOYEE);
        user3.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user3);

        List<User> ivanovs = userDao.findUserByFullName("Иванов");
        assertEquals(2, ivanovs.size()); // Иванов Иван и Иванова Мария
    }

    @Test
    @DisplayName("Позитивный тест: поиск пользователей по отделу")
    void testFindUsersByDepartment() throws AppException {
        Integer deptId = 1;

        User user1 = new User();
        user1.setLogin("user1");
        user1.setFullName("Пользователь 1");
        user1.setRole(UserRole.EMPLOYEE);
        user1.setStatus(UserStatus.ACTIVE);
        user1.setDepartmentId(deptId);
        userDao.addUser(user1);

        User user2 = new User();
        user2.setLogin("user2");
        user2.setFullName("Пользователь 2");
        user2.setRole(UserRole.EMPLOYEE);
        user2.setStatus(UserStatus.ACTIVE);
        user2.setDepartmentId(deptId);
        userDao.addUser(user2);

        User user3 = new User();
        user3.setLogin("user3");
        user3.setFullName("Пользователь 3");
        user3.setRole(UserRole.EMPLOYEE);
        user3.setStatus(UserStatus.ACTIVE);
        user3.setDepartmentId(2); // Другой отдел
        userDao.addUser(user3);

        List<User> deptUsers = userDao.findUsersByDepartment(deptId);
        assertEquals(2, deptUsers.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление пользователя")
    void testUpdateUser() throws AppException {
        User user = new User();
        user.setLogin("test_user_3");
        user.setFullName("Старое Имя");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user);

        user.setFullName("Новое Имя");
        user.setRole(UserRole.MANAGER);
        assertDoesNotThrow(() -> userDao.updateUser(user));

        User updated = userDao.getUserById(user.getId());
        assertEquals("Новое Имя", updated.getFullName());
        assertEquals(UserRole.MANAGER, updated.getRole());
    }

    @Test
    @DisplayName("Позитивный тест: удаление пользователя")
    void testDeleteUser() throws AppException {
        User user = new User();
        user.setLogin("test_user_4");
        user.setFullName("Пользователь для удаления");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user);

        Integer userId = user.getId();
        assertDoesNotThrow(() -> userDao.deleteUser(userId));

        assertThrows(AppException.class, () -> userDao.getUserById(userId));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего пользователя по ID")
    void testGetUserByIdNotFound() {
        assertThrows(AppException.class, () -> userDao.getUserById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего пользователя по логину")
    void testFindUserByLoginNotFound() {
        assertThrows(AppException.class, () -> userDao.findUserByLogin("nonexistent"));
    }

    @Test
    @DisplayName("Негативный тест: поиск пользователей в несуществующем отделе")
    void testFindUsersByDepartmentNotFound() throws AppException {
        List<User> users = userDao.findUsersByDepartment(999);
        assertEquals(0, users.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего пользователя")
    void testUpdateNonExistentUser() {
        User user = new User();
        user.setId(999);
        user.setLogin("fake");
        user.setFullName("Фейковый");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        assertThrows(AppException.class, () -> userDao.updateUser(user));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего пользователя")
    void testDeleteNonExistentUser() {
        assertThrows(AppException.class, () -> userDao.deleteUser(999));
    }
}