package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.Department;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DepartmentDaoIntegrationTest {

    private static final String CSV_FILE = "data/departments.csv";
    private static final String XML_FILE = "data/departments.xml";

    private static DepartmentDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<Department> csvProvider;
    private static XmlDataProvider<Department> xmlProvider;
    private static JdbcDataProvider<Department> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new DepartmentDao();

        Properties config = new Properties();
        try (InputStream in = DepartmentDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, Department.class, "name");
        xmlProvider = new XmlDataProvider<>(XML_FILE, Department.class);

        DepartmentDaoJdbc jdbcDao = new DepartmentDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "department");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено отделов: " + dao.getAllDepartments().size());
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление отдела")
    void testCreate() throws AppException {
        String uniqueName = "test_dept_create_" + System.currentTimeMillis();
        Department dept = new Department();
        dept.setName(uniqueName);

        int beforeCount = dao.getAllDepartments().size();
        dao.addDepartment(dept);
        dao.saveToStorage();
        int afterCount = dao.getAllDepartments().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(dept.getId());
        System.out.println("✅ CREATE: Отдел '" + uniqueName + "' добавлен с ID=" + dept.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение отдела из хранилищ")
    void testRead() throws AppException {
        String uniqueName = "test_dept_read_" + System.currentTimeMillis();
        Department dept = new Department();
        dept.setName(uniqueName);

        dao.addDepartment(dept);
        dao.saveToStorage();

        Department found = dao.getDepartmentById(dept.getId());

        assertNotNull(found);
        assertEquals(uniqueName, found.getName());
        System.out.println("✅ READ: Отдел '" + uniqueName + "' прочитан с ID=" + found.getId());
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление отдела")
    void testUpdate() throws AppException {
        String uniqueName = "test_dept_update_" + System.currentTimeMillis();
        Department dept = new Department();
        dept.setName(uniqueName);

        dao.addDepartment(dept);
        dao.saveToStorage();

        dept.setName(uniqueName + "_UPDATED");

        dao.updateDepartment(dept);
        dao.saveToStorage();

        Department updatedDept = dao.getDepartmentById(dept.getId());
        assertEquals(uniqueName + "_UPDATED", updatedDept.getName());
        System.out.println("✅ UPDATE: Отдел с ID=" + dept.getId() + " обновлён.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление отдела")
    void testDelete() throws AppException {
        String uniqueName = "test_dept_delete_" + System.currentTimeMillis();
        Department dept = new Department();
        dept.setName(uniqueName);

        dao.addDepartment(dept);
        dao.saveToStorage();

        Long idToDelete = dept.getId();
        int beforeCount = dao.getAllDepartments().size();

        dao.deleteDepartment(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllDepartments().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getDepartmentById(idToDelete));
        System.out.println("✅ DELETE: Отдел с ID=" + idToDelete + " удалён. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllDepartments().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("Финальное количество отделов: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println(" ВСЕ ИНТЕГРАЦИОННЫЕ ТЕСТЫ ЗАВЕРШЕНЫ!");
    }
}