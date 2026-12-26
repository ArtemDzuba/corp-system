package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.EnrollmentStatus;
import ru.sfedu.corp.beans.TrainingEnrollment;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TrainingEnrollmentDaoIntegrationTest {

    private static final String CSV_FILE = "data/training_enrollments.csv";
    private static final String XML_FILE = "data/training_enrollments.xml";

    private static TrainingEnrollmentDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<TrainingEnrollment> csvProvider;
    private static XmlDataProvider<TrainingEnrollment> xmlProvider;
    private static JdbcDataProvider<TrainingEnrollment> jdbcProvider;

    private static Long validUserId = 1L;
    private static Long validCourseId = 1L;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new TrainingEnrollmentDao();

        Properties config = new Properties();
        try (InputStream in = TrainingEnrollmentDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, TrainingEnrollment.class, "userId", "courseId", "status", "enrolledAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, TrainingEnrollment.class);

        TrainingEnrollmentDaoJdbc jdbcDao = new TrainingEnrollmentDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "training_enrollment");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено записей на курсы: " + dao.getAllTrainingEnrollments().size());

        validUserId = 1L;
        validCourseId = 1L;
    }

    private TrainingEnrollment createEnrollment(EnrollmentStatus status) {
        TrainingEnrollment e = new TrainingEnrollment();
        e.setUserId(validUserId);
        e.setCourseId(validCourseId);
        e.setStatus(status);
        e.setEnrolledAt(LocalDateTime.now());
        return e;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление записи на курс")
    void testCreate() throws AppException {
        TrainingEnrollment e = createEnrollment(EnrollmentStatus.ENROLLED);

        int beforeCount = dao.getAllTrainingEnrollments().size();
        dao.addTrainingEnrollment(e);
        dao.saveToStorage();
        int afterCount = dao.getAllTrainingEnrollments().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(e.getId());
        System.out.println("✅ CREATE: Запись добавлена с ID=" + e.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение записи по ID")
    void testRead() throws AppException {
        TrainingEnrollment e = createEnrollment(EnrollmentStatus.ENROLLED);
        dao.addTrainingEnrollment(e);
        dao.saveToStorage();

        TrainingEnrollment found = dao.getTrainingEnrollmentById(e.getId());
        assertNotNull(found);
        assertEquals(validCourseId, found.getCourseId());
        System.out.println("✅ READ: Запись с ID=" + found.getId() + " прочитана.");
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление записи")
    void testUpdate() throws AppException {
        TrainingEnrollment e = createEnrollment(EnrollmentStatus.ENROLLED);
        dao.addTrainingEnrollment(e);
        dao.saveToStorage();

        e.setStatus(EnrollmentStatus.COMPLETED);

        dao.updateTrainingEnrollment(e);
        dao.saveToStorage();

        TrainingEnrollment updated = dao.getTrainingEnrollmentById(e.getId());
        assertEquals(EnrollmentStatus.COMPLETED, updated.getStatus());
        System.out.println("✅ UPDATE: Запись с ID=" + e.getId() + " обновлена.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление записи")
    void testDelete() throws AppException {
        TrainingEnrollment e = createEnrollment(EnrollmentStatus.ENROLLED);
        dao.addTrainingEnrollment(e);
        dao.saveToStorage();

        long idToDelete = e.getId();
        int beforeCount = dao.getAllTrainingEnrollments().size();

        dao.deleteTrainingEnrollment(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllTrainingEnrollments().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getTrainingEnrollmentById(idToDelete));
        System.out.println("✅ DELETE: Запись с ID=" + idToDelete + " удалена. Всего: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllTrainingEnrollments().size();
        } catch (Exception e) {
            finalCount = -1;
        }

        System.out.println("📁 Финальное количество записей: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("📁 Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты TrainingEnrollment завершены!");
    }
}