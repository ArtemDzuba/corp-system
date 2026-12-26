package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.TrainingCourse;
import ru.sfedu.corp.beans.TrainingStatus;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TrainingCourseDaoIntegrationTest {

    private static final String CSV_FILE = "data/training_courses.csv";
    private static final String XML_FILE = "data/training_courses.xml";

    private static TrainingCourseDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<TrainingCourse> csvProvider;
    private static XmlDataProvider<TrainingCourse> xmlProvider;
    private static JdbcDataProvider<TrainingCourse> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new TrainingCourseDao();

        Properties config = new Properties();
        try (InputStream in = TrainingCourseDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, TrainingCourse.class,
                "title", "description", "provider", "startDate", "endDate", "status");
        xmlProvider = new XmlDataProvider<>(XML_FILE, TrainingCourse.class);

        TrainingCourseDaoJdbc jdbcDao = new TrainingCourseDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "training_course");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено курсов: " + dao.getAllTrainingCourses().size());
    }

    private TrainingCourse createCourse(String uniqueTitle, String desc, String provider, TrainingStatus status) {
        TrainingCourse c = new TrainingCourse();
        c.setTitle(uniqueTitle);
        c.setDescription(desc);
        c.setProvider(provider);
        c.setStartDate(LocalDate.now().plusDays(7));
        c.setEndDate(LocalDate.now().plusDays(30));
        c.setStatus(status);
        return c;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление курса (БД + Файлы)")
    void testCreate() throws AppException {
        String uniqueTitle = "Course_CREATE_" + System.currentTimeMillis();
        TrainingCourse c = createCourse(uniqueTitle, "Описание курса", "Учебный центр", TrainingStatus.PUBLISHED);

        int beforeCount = dao.getAllTrainingCourses().size();
        dao.addTrainingCourse(c);
        dao.saveToStorage();
        int afterCount = dao.getAllTrainingCourses().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(c.getId());
        System.out.println("✅ CREATE: Курс добавлен с ID=" + c.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение курса по ID")
    void testRead() throws AppException {
        String uniqueTitle = "Course_READ_" + System.currentTimeMillis();
        TrainingCourse c = createCourse(uniqueTitle, "Описание чтения", "Онлайн-платформа", TrainingStatus.DRAFT);
        dao.addTrainingCourse(c);
        dao.saveToStorage();

        TrainingCourse found = dao.getTrainingCourseById(c.getId());
        assertNotNull(found);
        assertEquals("Описание чтения", found.getDescription());
        System.out.println("✅ READ: Курс с ID=" + found.getId() + " прочитан.");
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление курса (БД + Файлы)")
    void testUpdate() throws AppException {
        String uniqueTitle = "Course_UPD_" + System.currentTimeMillis();
        TrainingCourse c = createCourse(uniqueTitle, "Старое описание", "Старый провайдер", TrainingStatus.DRAFT);
        dao.addTrainingCourse(c);
        dao.saveToStorage();

        c.setTitle(uniqueTitle + "_UPDATED");
        c.setStatus(TrainingStatus.ARCHIVED);
        c.setProvider("Новый провайдер");
        c.setDescription("Новое описание");

        dao.updateTrainingCourse(c);
        dao.saveToStorage();

        TrainingCourse updated = dao.getTrainingCourseById(c.getId());
        assertEquals(TrainingStatus.ARCHIVED, updated.getStatus());
        assertEquals("Новый провайдер", updated.getProvider());
        System.out.println("✅ UPDATE: Курс с ID=" + c.getId() + " обновлён.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление курса (глубокая отладка)")
    void testDelete() throws AppException {
        // 1. Создаем курс
        String uniqueTitle = "Course_DEL_" + System.currentTimeMillis();
        TrainingCourse c = createCourse(uniqueTitle, "Курс для удаления", "Провайдер", TrainingStatus.DRAFT);

        System.out.println("🔍 ШАГ 1: ДО добавления. Курсов в памяти: " + dao.getAllTrainingCourses().size());

        // 2. Добавляем в память
        dao.addTrainingCourse(c);
        System.out.println("🔍 ШАГ 2: ПОСЛЕ добавления. Присвоенный ID: " + c.getId() + ". Курсов в памяти: " + dao.getAllTrainingCourses().size());

        // 3. Сохраняем в файлы/БД
        dao.saveToStorage();
        System.out.println("💾 ШАГ 3: Вызван saveToStorage(). Данные записаны в CSV/XML/БД.");

        Long idToDelete = c.getId();

        // 4. Удаляем из памяти через DAO
        System.out.println("🔍 ШАГ 4: Вызываем dao.deleteTrainingCourse(" + idToDelete + ")...");
        dao.deleteTrainingCourse(idToDelete);

        int sizeAfterDelete = dao.getAllTrainingCourses().size();
        System.out.println("🔍 ШАГ 5: ПОСЛЕ удаления. Курсов в памяти: " + sizeAfterDelete);

        if (sizeAfterDelete > 0) {
            // Проверяем, остался ли этот конкретный ID в списке
            boolean stillExists = dao.getAllTrainingCourses().stream()
                    .anyMatch(x -> x.getId() != null && x.getId().equals(idToDelete));
            if (stillExists) {
                fail("❌ ОШИБКА DAO: Курс с ID=" + idToDelete + " НЕ БЫЛ удален из списка в памяти!");
            }
        }

        // 6. Сохраняем ОБНОВЛЕННЫЙ (уменьшенный) список в хранилища
        System.out.println("💾 ШАГ 6: Вызываем saveToStorage() для записи обновленного списка в файлы...");
        dao.saveToStorage();

        System.out.println("🎉 ШАГ 7: Тест завершен. Теперь открой файл data/training_courses.csv.");
        System.out.println("   Там НЕ ДОЛЖНО быть строки с ID=" + idToDelete + " и названием '" + uniqueTitle + "'");

        // Финальная ассерция для JUnit
        assertFalse(dao.getAllTrainingCourses().stream().anyMatch(x -> x.getId().equals(idToDelete)));
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllTrainingCourses().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("📁 Финальное количество курсов: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("📁 Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты TrainingCourse завершены!");
    }
}