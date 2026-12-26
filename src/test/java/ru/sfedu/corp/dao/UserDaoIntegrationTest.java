package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserDaoIntegrationTest {

    private static final String CSV_FILE = "data/users.csv";
    private static final String XML_FILE = "data/users.xml";

    private static UserDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<User> csvProvider;
    private static XmlDataProvider<User> xmlProvider;
    private static JdbcDataProvider<User> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new UserDao();

        Properties config = new Properties();
        try (InputStream in = UserDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, User.class,
                "login", "passwordHash", "fullName", "email", "phone", "birthDate",
                "position", "role", "status", "departmentId", "createdAt", "updatedAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, User.class);

        UserDaoJdbc userDaoJdbc = new UserDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(userDaoJdbc, "user_entity");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println(" Загружено из хранилищ пользователей: " + dao.getAllUsers().size());
    }

    private User createUser(String uniqueLogin, String fullName) {
        User u = new User();
        u.setLogin(uniqueLogin);
        u.setPasswordHash("hash_" + System.currentTimeMillis());
        u.setFullName(fullName);
        u.setEmail(uniqueLogin + "@test.com");
        u.setPhone("+79990000000");
        u.setBirthDate(java.time.LocalDate.of(1990, 1, 15));
        u.setPosition("Tester");
        u.setRole(UserRole.EMPLOYEE);
        u.setStatus(UserStatus.ACTIVE);
        u.setDepartmentId(1L);
        u.setCreatedAt(LocalDateTime.now());
        u.setUpdatedAt(LocalDateTime.now());
        return u;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление пользователя (накопительный режим)")
    void testCreate() throws AppException {
        String uniqueLogin = "test_create_" + System.currentTimeMillis();
        User u = createUser(uniqueLogin, "Пользователь из CREATE");

        int beforeCount = dao.getAllUsers().size();
        dao.addUser(u);
        dao.saveToStorage();
        int afterCount = dao.getAllUsers().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(u.getId());
        System.out.println("✅ CREATE: ID=" + u.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение пользователя по ID")
    void testRead() throws AppException {
        String uniqueLogin = "test_read_" + System.currentTimeMillis();
        User u = createUser(uniqueLogin, "Пользователь из READ");
        dao.addUser(u);
        dao.saveToStorage();

        User found = dao.getUserById(u.getId());
        assertEquals("Пользователь из READ", found.getFullName());
        System.out.println("✅ READ: ID=" + found.getId() + ". Всего: " + dao.getAllUsers().size());
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление пользователя")
    void testUpdate() throws AppException {
        String uniqueLogin = "test_update_" + System.currentTimeMillis();
        User u = createUser(uniqueLogin, "Старое Имя из UPDATE");
        dao.addUser(u);
        dao.saveToStorage();

        u.setFullName("Новое Имя из UPDATE");
        dao.updateUser(u);
        dao.saveToStorage();

        User updated = dao.getUserById(u.getId());
        assertEquals("Новое Имя из UPDATE", updated.getFullName());
        System.out.println("✅ UPDATE: ID=" + u.getId() + ". Всего: " + dao.getAllUsers().size());
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление пользователя")
    void testDelete() throws AppException {
        String uniqueLogin = "test_delete_" + System.currentTimeMillis();
        User u = createUser(uniqueLogin, "Пользователь из DELETE");
        dao.addUser(u);
        dao.saveToStorage();

        Long userId = u.getId();
        int beforeCount = dao.getAllUsers().size();

        dao.deleteUser(userId);
        dao.saveToStorage();

        int afterCount = dao.getAllUsers().size();
        assertEquals(beforeCount - 1, afterCount);
        assertThrows(AppException.class, () -> dao.getUserById(userId));
        System.out.println("✅ DELETE: ID=" + userId + ". Всего: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("Проверьте XML: " + new File(XML_FILE).getAbsolutePath());
        System.out.println("✅ Все CRUD-тесты завершены!");
    }
}