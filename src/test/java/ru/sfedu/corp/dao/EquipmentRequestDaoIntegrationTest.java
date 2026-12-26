package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.EquipmentRequest;
import ru.sfedu.corp.beans.EquipmentRequestKind;
import ru.sfedu.corp.beans.EquipmentRequestStatus;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EquipmentRequestDaoIntegrationTest {

    private static final String CSV_FILE = "data/equipment_requests.csv";
    private static final String XML_FILE = "data/equipment_requests.xml";

    private static EquipmentRequestDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<EquipmentRequest> csvProvider;
    private static XmlDataProvider<EquipmentRequest> xmlProvider;
    private static JdbcDataProvider<EquipmentRequest> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new EquipmentRequestDao();

        Properties config = new Properties();
        try (InputStream in = EquipmentRequestDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}


        csvProvider = new CsvDataProvider<>(CSV_FILE, EquipmentRequest.class,
                "kind", "description", "status", "equipmentId", "authorId", "createdAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, EquipmentRequest.class);

        EquipmentRequestDaoJdbc jdbcDao = new EquipmentRequestDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "equipment_request");


        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));


        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено заявок на оборудование: " + dao.getAllEquipmentRequests().size());
    }

    private EquipmentRequest createRequest(EquipmentRequestStatus status, String uniqueDesc) {
        EquipmentRequest r = new EquipmentRequest();
        r.setEquipmentId(1L);
        r.setAuthorId(1L);
        r.setKind(EquipmentRequestKind.REPLACEMENT);
        r.setStatus(status);
        r.setDescription(uniqueDesc);
        r.setCreatedAt(LocalDateTime.now());
        return r;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление заявки на оборудование")
    void testCreate() throws AppException {
        String uniqueDesc = "test_eq_req_create_" + System.currentTimeMillis();
        EquipmentRequest r = createRequest(EquipmentRequestStatus.NEW, uniqueDesc);

        int beforeCount = dao.getAllEquipmentRequests().size();
        dao.addEquipmentRequest(r);
        dao.saveToStorage();
        int afterCount = dao.getAllEquipmentRequests().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(r.getId());
        System.out.println("✅ CREATE: Заявка добавлена с ID=" + r.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение заявки")
    void testRead() throws AppException {
        String uniqueDesc = "test_eq_req_read_" + System.currentTimeMillis();
        EquipmentRequest r = createRequest(EquipmentRequestStatus.NEW, uniqueDesc);

        dao.addEquipmentRequest(r);
        dao.saveToStorage();

        EquipmentRequest found = dao.getEquipmentRequestById(r.getId());

        assertNotNull(found);
        assertEquals(uniqueDesc, found.getDescription());
        assertEquals(EquipmentRequestStatus.NEW, found.getStatus());
        System.out.println("✅ READ: Заявка с ID=" + found.getId() + " прочитана.");
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление заявки")
    void testUpdate() throws AppException {
        String uniqueDesc = "test_eq_req_update_" + System.currentTimeMillis();
        EquipmentRequest r = createRequest(EquipmentRequestStatus.NEW, uniqueDesc);

        dao.addEquipmentRequest(r);
        dao.saveToStorage();

        r.setStatus(EquipmentRequestStatus.APPROVED);
        r.setDescription(uniqueDesc + "_APPROVED");

        dao.updateEquipmentRequest(r);
        dao.saveToStorage();

        EquipmentRequest updated = dao.getEquipmentRequestById(r.getId());
        assertEquals(EquipmentRequestStatus.APPROVED, updated.getStatus());
        assertEquals(uniqueDesc + "_APPROVED", updated.getDescription());
        System.out.println("✅ UPDATE: Заявка с ID=" + r.getId() + " обновлена.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление заявки")
    void testDelete() throws AppException {
        String uniqueDesc = "test_eq_req_delete_" + System.currentTimeMillis();
        EquipmentRequest r = createRequest(EquipmentRequestStatus.NEW, uniqueDesc);

        dao.addEquipmentRequest(r);
        dao.saveToStorage();

        Long idToDelete = r.getId();
        int beforeCount = dao.getAllEquipmentRequests().size();

        dao.deleteEquipmentRequest(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllEquipmentRequests().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getEquipmentRequestById(idToDelete));
        System.out.println("✅ DELETE: Заявка с ID=" + idToDelete + " удалена. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllEquipmentRequests().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("Финальное количество заявок на оборудование: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты EquipmentRequest завершены!");
    }
}