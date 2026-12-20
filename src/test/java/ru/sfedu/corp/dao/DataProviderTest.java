package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.exception.AppException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class DataProviderTest {

    private static final String TEST_CSV_PATH = "data/test_users.csv";
    private static final String TEST_XML_PATH = "data/test_users.xml";

    @BeforeEach
    void setUp() throws Exception {
        Files.deleteIfExists(Paths.get(TEST_CSV_PATH));
        Files.deleteIfExists(Paths.get(TEST_XML_PATH));
    }

    @Test
    @DisplayName("Позитивный тест: CSV - сохранение и реальная загрузка по ID из файла")
    void testCsvSaveAndLoadFromFile() throws AppException {
        CsvDataProvider<User> writer = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        writer.save(user);
        assertTrue(new File(TEST_CSV_PATH).exists(), "CSV файл должен быть создан");

        CsvDataProvider<User> reader = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User loaded = reader.loadById(1L);
        assertNotNull(loaded, "Пользователь должен быть загружен из файла");
        assertEquals("test_user", loaded.getLogin());
        assertEquals("Тестовый Пользователь", loaded.getFullName());
    }

    @Test
    @DisplayName("Позитивный тест: CSV - обновление с проверкой через новый экземпляр")
    void testCsvUpdateAndVerifyFromFile() throws AppException {
        CsvDataProvider<User> writer = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Старое имя");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        writer.save(user);

        user.setFullName("Новое имя");
        writer.update(user);

        CsvDataProvider<User> reader = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User loaded = reader.loadById(1L);
        assertEquals("Новое имя", loaded.getFullName());
    }

    @Test
    @DisplayName("Позитивный тест: CSV - удаление с проверкой через новый экземпляр")
    void testCsvDeleteAndVerifyFromFile() throws AppException {
        CsvDataProvider<User> writer = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        writer.save(user);
        writer.deleteById(1L);

        CsvDataProvider<User> reader = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        assertThrows(AppException.class, () -> reader.loadById(1L));
    }

    @Test
    @DisplayName("Позитивный тест: CSV - сохранение с проверкой содержимого файла")
    void testCsvSave() throws AppException {
        CsvDataProvider<User> writer = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setEmail("test@example.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        writer.save(user);

        File file = new File(TEST_CSV_PATH);
        assertTrue(file.exists(), "CSV файл должен быть создан");
        assertTrue(file.length() > 0, "CSV файл не должен быть пустым");

        try (BufferedReader reader = new BufferedReader(new FileReader(TEST_CSV_PATH))) {
            String header = reader.readLine();
            assertNotNull(header, "Заголовок CSV должен существовать");
            assertEquals("id;login;fullName;email;role;status", header, "Заголовок должен соответствовать declared полям");

            String dataLine = reader.readLine();
            assertNotNull(dataLine, "Строка с данными должна существовать");
            assertTrue(dataLine.startsWith("1;"), "Строка должна начинаться с ID=1");
            assertTrue(dataLine.contains("test_user"), "Строка должна содержать login");
            assertTrue(dataLine.contains("Тестовый Пользователь"), "Строка должна содержать fullName");
        } catch (IOException e) {
            fail("Ошибка чтения CSV файла: " + e.getMessage());
        }

        CsvDataProvider<User> reader2 = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");
        User loaded = reader2.loadById(1L);
        assertNotNull(loaded, "Пользователь должен быть загружен из файла");
        assertEquals("test_user", loaded.getLogin());
        assertEquals("Тестовый Пользователь", loaded.getFullName());
        assertEquals("test@example.com", loaded.getEmail());
    }

    @Test
    @DisplayName("Негативный тест: CSV - загрузка несуществующего ID")
    void testCsvLoadByIdNotFound() throws AppException {
        CsvDataProvider<User> provider = new CsvDataProvider<>(
                TEST_CSV_PATH, User.class, "login", "fullName", "email", "role", "status");

        assertThrows(AppException.class, () -> provider.loadById(999L));
    }

    @Test
    @DisplayName("Позитивный тест: XML - сохранение с проверкой содержимого файла")
    void testXmlSave() throws AppException {
        // 1. Сохраняем сущность
        XmlDataProvider<User> writer = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setEmail("test@example.com");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        writer.save(user);

        File file = new File(TEST_XML_PATH);
        assertTrue(file.exists(), "XML файл должен быть создан");
        assertTrue(file.length() > 0, "XML файл не должен быть пустым");

        try (BufferedReader reader = new BufferedReader(new FileReader(TEST_XML_PATH))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            String xml = content.toString();

            assertTrue(xml.contains("<id>1</id>") || xml.contains("<id>1</id>"),
                    "XML должен содержать ID=1");
            assertTrue(xml.contains("test_user"), "XML должен содержать login");
            assertTrue(xml.contains("Тестовый Пользователь"), "XML должен содержать fullName");
        } catch (IOException e) {
            fail("Ошибка чтения XML файла: " + e.getMessage());
        }

        XmlDataProvider<User> reader2 = new XmlDataProvider<>(TEST_XML_PATH, User.class);
        User loaded = reader2.loadById(1L);
        assertNotNull(loaded);
        assertEquals("test_user", loaded.getLogin());
        assertEquals("Тестовый Пользователь", loaded.getFullName());
    }

    @Test
    @DisplayName("Позитивный тест: XML - обновление с проверкой через новый экземпляр")
    void testXmlUpdateAndVerifyFromFile() throws AppException {
        XmlDataProvider<User> writer = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Старое имя");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        writer.save(user);

        user.setFullName("Новое имя");
        writer.update(user);

        XmlDataProvider<User> reader = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User loaded = reader.loadById(1L);
        assertEquals("Новое имя", loaded.getFullName());
    }

    @Test
    @DisplayName("Позитивный тест: XML - удаление с проверкой через новый экземпляр")
    void testXmlDeleteAndVerifyFromFile() throws AppException {
        XmlDataProvider<User> writer = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        User user = new User();
        user.setId(1L);
        user.setLogin("test_user");
        user.setFullName("Тестовый Пользователь");
        user.setRole(UserRole.EMPLOYEE);
        user.setStatus(UserStatus.ACTIVE);

        writer.save(user);
        writer.deleteById(1L);

        XmlDataProvider<User> reader = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        assertThrows(AppException.class, () -> reader.loadById(1L));
    }

    @Test
    @DisplayName("Позитивный тест: XML - saveAll с проверкой через новый экземпляр")
    void testXmlSaveAllAndVerifyFromFile() throws AppException {
        XmlDataProvider<User> writer = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        List<User> users = new ArrayList<>();
        for (long i = 1; i <= 3; i++) {
            User user = new User();
            user.setId(i);
            user.setLogin("user" + i);
            user.setFullName("Пользователь " + i);
            user.setRole(UserRole.EMPLOYEE);
            user.setStatus(UserStatus.ACTIVE);
            users.add(user);
        }

        writer.saveAll(users);

        XmlDataProvider<User> reader = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        List<User> loaded = reader.loadAll();
        assertEquals(3, loaded.size());
    }

    @Test
    @DisplayName("Негативный тест: XML - загрузка несуществующего ID")
    void testXmlLoadByIdNotFound() throws AppException {
        XmlDataProvider<User> provider = new XmlDataProvider<>(TEST_XML_PATH, User.class);

        assertThrows(AppException.class, () -> provider.loadById(999L));
    }
}