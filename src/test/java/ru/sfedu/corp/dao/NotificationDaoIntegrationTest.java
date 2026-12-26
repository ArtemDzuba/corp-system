package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.Notification;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class NotificationDaoIntegrationTest {

    private static final String CSV_FILE = "data/notifications.csv";
    private static final String XML_FILE = "data/notifications.xml";

    private static NotificationDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<Notification> csvProvider;
    private static XmlDataProvider<Notification> xmlProvider;
    private static JdbcDataProvider<Notification> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new NotificationDao();

        Properties config = new Properties();
        try (InputStream in = NotificationDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, Notification.class, "recipientId", "message", "read", "createdAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, Notification.class);

        NotificationDaoJdbc jdbcDao = new NotificationDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "notification");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено уведомлений: " + dao.getAllNotifications().size());
    }

    private Notification createNotification(String uniqueMessage, Boolean read) {
        Notification n = new Notification();
        n.setRecipientId(1L);
        n.setMessage(uniqueMessage);
        n.setRead(read);
        n.setCreatedAt(LocalDateTime.now());
        return n;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление уведомления")
    void testCreate() throws AppException {
        String uniqueMessage = "test_notif_create_" + System.currentTimeMillis();
        Notification n = createNotification(uniqueMessage, false);

        int beforeCount = dao.getAllNotifications().size();
        dao.addNotification(n);
        dao.saveToStorage();
        int afterCount = dao.getAllNotifications().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(n.getId());
        System.out.println("✅ CREATE: Уведомление добавлено с ID=" + n.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение уведомления")
    void testRead() throws AppException {
        String uniqueMessage = "test_notif_read_" + System.currentTimeMillis();
        Notification n = createNotification(uniqueMessage, true);

        dao.addNotification(n);
        dao.saveToStorage();

        Notification found = dao.getNotificationById(n.getId());

        assertNotNull(found);
        assertEquals(uniqueMessage, found.getMessage());
        assertTrue(found.getRead());
        System.out.println("✅ READ: Уведомление с ID=" + found.getId() + " прочитано.");
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление уведомления")
    void testUpdate() throws AppException {
        String uniqueMessage = "test_notif_update_" + System.currentTimeMillis();
        Notification n = createNotification(uniqueMessage, false);

        dao.addNotification(n);
        dao.saveToStorage();

        n.setMessage(uniqueMessage + "_READ");
        n.setRead(true);

        dao.updateNotification(n);
        dao.saveToStorage();

        Notification updated = dao.getNotificationById(n.getId());
        assertEquals(uniqueMessage + "_READ", updated.getMessage());
        assertTrue(updated.getRead());
        System.out.println("✅ UPDATE: Уведомление с ID=" + n.getId() + " обновлено.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление уведомления")
    void testDelete() throws AppException {
        String uniqueMessage = "test_notif_delete_" + System.currentTimeMillis();
        Notification n = createNotification(uniqueMessage, false);

        dao.addNotification(n);
        dao.saveToStorage();

        Long idToDelete = n.getId();
        int beforeCount = dao.getAllNotifications().size();

        dao.deleteNotification(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllNotifications().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getNotificationById(idToDelete));
        System.out.println("✅ DELETE: Уведомление с ID=" + idToDelete + " удалено. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllNotifications().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("Финальное количество уведомлений: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты Notification завершены!");
    }
}