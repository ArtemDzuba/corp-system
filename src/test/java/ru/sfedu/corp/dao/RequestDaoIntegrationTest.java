package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.Request;
import ru.sfedu.corp.beans.RequestStatus;
import ru.sfedu.corp.beans.RequestType;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RequestDaoIntegrationTest {

    private static final String CSV_FILE = "data/requests.csv";
    private static final String XML_FILE = "data/requests.xml";

    private static RequestDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<Request> csvProvider;
    private static XmlDataProvider<Request> xmlProvider;
    private static JdbcDataProvider<Request> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new RequestDao();

        Properties config = new Properties();
        try (InputStream in = RequestDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, Request.class,
                "title", "type", "status", "description", "authorId",
                "startDate", "endDate", "createdAt", "updatedAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, Request.class);

        RequestDaoJdbc jdbcDao = new RequestDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "request");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено заявок: " + dao.getAllRequests().size());
    }

    private Request createRequest(String uniqueTitle, RequestType type, RequestStatus status) {
        Request req = new Request();
        req.setTitle(uniqueTitle);
        req.setType(type);
        req.setStatus(status);
        req.setDescription("Описание заявки: " + uniqueTitle);
        req.setAuthorId(1L);
        req.setStartDate(LocalDate.now().plusDays(7));
        req.setEndDate(LocalDate.now().plusDays(14));
        req.setCreatedAt(LocalDateTime.now());
        req.setUpdatedAt(LocalDateTime.now());
        return req;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление заявки со ВСЕМИ полями")
    void testCreate() throws AppException {
        String uniqueTitle = "test_req_create_" + System.currentTimeMillis();
        Request req = createRequest(uniqueTitle, RequestType.VACATION, RequestStatus.SUBMITTED);

        int beforeCount = dao.getAllRequests().size();
        dao.addRequest(req);
        dao.saveToStorage();
        int afterCount = dao.getAllRequests().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(req.getId());
        System.out.println("✅ CREATE: Заявка '" + uniqueTitle + "' добавлена с ID=" + req.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение заявки из хранилищ")
    void testRead() throws AppException {
        String uniqueTitle = "test_req_read_" + System.currentTimeMillis();
        Request req = createRequest(uniqueTitle, RequestType.BUSINESS_TRIP, RequestStatus.SUBMITTED);

        dao.addRequest(req);
        dao.saveToStorage();

        Request found = dao.getRequestById(req.getId());

        assertNotNull(found);
        assertEquals(uniqueTitle, found.getTitle());
        assertEquals(RequestType.BUSINESS_TRIP, found.getType());
        assertNotNull(found.getDescription());
        System.out.println("✅ READ: Заявка '" + uniqueTitle + "' прочитана с ID=" + found.getId());
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление заявки")
    void testUpdate() throws AppException {
        String uniqueTitle = "test_req_update_" + System.currentTimeMillis();
        Request req = createRequest(uniqueTitle, RequestType.VACATION, RequestStatus.SUBMITTED);

        dao.addRequest(req);
        dao.saveToStorage();

        req.setTitle(uniqueTitle + "_UPDATED");
        req.setStatus(RequestStatus.APPROVED);
        req.setDescription("Обновлено в тесте");
        req.setUpdatedAt(LocalDateTime.now());

        dao.updateRequest(req);
        dao.saveToStorage();

        Request updatedReq = dao.getRequestById(req.getId());
        assertEquals(RequestStatus.APPROVED, updatedReq.getStatus());
        assertEquals("Обновлено в тесте", updatedReq.getDescription());
        System.out.println("✅ UPDATE: Заявка с ID=" + req.getId() + " обновлена.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление заявки")
    void testDelete() throws AppException {
        String uniqueTitle = "test_req_delete_" + System.currentTimeMillis();
        Request req = createRequest(uniqueTitle, RequestType.VACATION, RequestStatus.SUBMITTED);

        dao.addRequest(req);
        dao.saveToStorage();

        Long idToDelete = req.getId();
        int beforeCount = dao.getAllRequests().size();

        dao.deleteRequest(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllRequests().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getRequestById(idToDelete));
        System.out.println("✅ DELETE: Заявка с ID=" + idToDelete + " удалена. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllRequests().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("Финальное количество заявок: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты Request завершены!");
    }
}