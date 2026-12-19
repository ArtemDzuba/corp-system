package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class DataProviderTest {

    private static final String TEST_CSV_PATH = "data/test_users.csv";
    private static final String TEST_XML_PATH = "data/test_users.xml";

    @BeforeEach
    void setUp() throws Exception {
        // Удаляем тестовые файлы перед каждым тестом
        Files.deleteIfExists(Paths.get(TEST_CSV_PATH));
        Files.deleteIfExists(Paths.get(TEST_XML_PATH));
    }

    @Test
    @DisplayName("Позитивный тест: CSV - сохранение одной сущности")
    void testCsvSave() throws AppException {
        CsvDataProvider<User> provider = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);

        assertTrue(new File(TEST_CSV_PATH).exists(), "CSV файл должен быть создан");
    }

    @Test
    @DisplayName("Позитивный тест: CSV - загрузка по ID")
    void testCsvLoadById() throws AppException {
        CsvDataProvider<User> provider = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);

        User loaded = provider.loadById(1L);
        assertNotNull(loaded);
        assertEquals("test_user", loaded.getLogin());
    }

    @Test
    @DisplayName("Позитивный тест: CSV - обновление сущности")
    void testCsvUpdate() throws AppException {
        CsvDataProvider<User> provider = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Старое имя");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);

        user.setFullName("Новое имя");
        provider.update(user);

        User loaded = provider.loadById(1L);
        assertEquals("Новое имя", loaded.getFullName());
    }

    @Test
    @DisplayName("Позитивный тест: CSV - удаление по ID")
    void testCsvDeleteById() throws AppException {
        CsvDataProvider<User> provider = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);
        provider.deleteById(1L);

        assertThrows(AppException.class, () -> provider.loadById(1L));
    }

    @Test
    @DisplayName("Позитивный тест: CSV - сохранение всех")
    void testCsvSaveAll() throws AppException {
        CsvDataProvider<User> provider = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            User user = new User();
            user.setId((long) i);
            user.setLogin("user" + i);
            user.setFullName("Пользователь " + i);
            user.setRole(UserRole.EMPLOYEE);
            user.setStatus(UserStatus.ACTIVE);
            users.add(user);
        }

        provider.saveAll(users);

        List<User> loaded = provider.loadAll();
        assertEquals(3, loaded.size());
    }

    @Test
    @DisplayName("Негативный тест: CSV - загрузка несуществующего ID")
    void testCsvLoadByIdNotFound() throws AppException {
        CsvDataProvider<User> provider = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        assertThrows(AppException.class, () -> provider.loadById(999L));
    }

    @Test
    @DisplayName("Позитивный тест: XML - сохранение одной сущности")
    void testXmlSave() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);

        assertTrue(new File(TEST_XML_PATH).exists(), "XML файл должен быть создан");
    }

    @Test
    @DisplayName("Позитивный тест: XML - загрузка по ID")
    void testXmlLoadById() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);

        User loaded = provider.loadById(1L);
        assertNotNull(loaded);
        assertEquals("test_user", loaded.getLogin());
    }

    @Test
    @DisplayName("Позитивный тест: XML - обновление сущности")
    void testXmlUpdate() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Старое имя");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);

        user.setFullName("Новое имя");
        provider.update(user);

        User loaded = provider.loadById(1L);
        assertEquals("Новое имя", loaded.getFullName());
    }

    @Test
    @DisplayName("Позитивный тест: XML - удаление по ID")
    void testXmlDeleteById() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        provider.save(user);
        provider.deleteById(1L);

        assertThrows(AppException.class, () -> provider.loadById(1L));
    }

    @Test
    @DisplayName("Позитивный тест: XML - сохранение всех")
    void testXmlSaveAll() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            User user = new User();
            user.setId((long) i);
            user.setLogin("user" + i);
            user.setFullName("Пользователь " + i);
            user.setRole(UserRole.EMPLOYEE);
            user.setStatus(UserStatus.ACTIVE);
            users.add(user);
        }

        provider.saveAll(users);

        List<User> loaded = provider.loadAll();
        assertEquals(3, loaded.size());
    }

    @Test
    @DisplayName("Негативный тест: XML - загрузка несуществующего ID")
    void testXmlLoadByIdNotFound() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        assertThrows(AppException.class, () -> provider.loadById(999L));
    }
}