package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.exception.AppException;

import java.nio.file.Files;
import java.nio.file.Paths;

public class DaoStorageTest {

    private static final String TEST_XML_PATH = "data/test_dao_users.xml";
    private AbstractUserDao userDao;

    @BeforeEach
    void setUp() throws Exception {
        Files.deleteIfExists(Paths.get(TEST_XML_PATH));
        userDao = new AbstractUserDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: DAO - сохранение в хранилище")
    void testSaveToStorage() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);
        userDao.setDataProvider(provider);

        User user = new User();
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user);

        userDao.saveToStorage();

        assertTrue(Files.exists(Paths.get(TEST_XML_PATH)), "Файл хранилища должен быть создан");
    }

    @Test
    @DisplayName("Позитивный тест: DAO - загрузка из хранилища")
    void testLoadFromStorage() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);
        userDao.setDataProvider(provider);

        User user = new User();
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user);
        userDao.saveToStorage();

        // Создаём новый DAO и загружаем из хранилища
        AbstractUserDao newUserDao = new AbstractUserDao() {};
        newUserDao.setDataProvider(provider);
        newUserDao.loadFromStorage();

        assertEquals(1, newUserDao.getAllUsers().size());
    }

    @Test
    @DisplayName("Позитивный тест: DAO - загрузка по ID из хранилища")
    void testLoadFromStorageById() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);
        userDao.setDataProvider(provider);

        User user = new User();
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);
        userDao.addUser(user);
        userDao.saveToStorage();

        User loaded = userDao.loadFromStorageById(user.getId());
        assertNotNull(loaded);
        assertEquals("test_user", loaded.getLogin());
    }

    @Test
    @DisplayName("Негативный тест: DAO - сохранение без провайдера")
    void testSaveToStorageWithoutProvider() {
        assertThrows(AppException.class, () -> userDao.saveToStorage());
    }

    @Test
    @DisplayName("Негативный тест: DAO - загрузка без провайдера")
    void testLoadFromStorageWithoutProvider() {
        assertThrows(AppException.class, () -> userDao.loadFromStorage());
    }
}