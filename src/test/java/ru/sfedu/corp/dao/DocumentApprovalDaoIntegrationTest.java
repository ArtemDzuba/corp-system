package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.ApprovalStatus;
import ru.sfedu.corp.beans.DocumentApproval;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DocumentApprovalDaoIntegrationTest {

    private static final String CSV_FILE = "data/document_approvals.csv";
    private static final String XML_FILE = "data/document_approvals.xml";

    private static DocumentApprovalDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<DocumentApproval> csvProvider;
    private static XmlDataProvider<DocumentApproval> xmlProvider;
    private static JdbcDataProvider<DocumentApproval> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new DocumentApprovalDao();

        Properties config = new Properties();
        try (InputStream in = DocumentApprovalDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, DocumentApproval.class,
                "documentId", "approverId", "orderIndex", "status", "comment", "decidedAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, DocumentApproval.class);

        DocumentApprovalDaoJdbc jdbcDao = new DocumentApprovalDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "document_approval");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено этапов согласования: " + dao.getAllDocumentApprovals().size());
    }

    private DocumentApproval createApproval(ApprovalStatus status, String uniqueComment) {
        DocumentApproval a = new DocumentApproval();
        a.setDocumentId(1L);
        a.setApproverId(1L);
        a.setOrderIndex(1L);
        a.setStatus(status);
        a.setComment(uniqueComment);
        a.setDecidedAt(LocalDateTime.now());
        return a;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление этапа согласования")
    void testCreate() throws AppException {
        String uniqueComment = "test_approval_create_" + System.currentTimeMillis();
        DocumentApproval a = createApproval(ApprovalStatus.PENDING, uniqueComment);

        int beforeCount = dao.getAllDocumentApprovals().size();
        dao.addDocumentApproval(a);
        dao.saveToStorage();
        int afterCount = dao.getAllDocumentApprovals().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(a.getId());
        System.out.println("✅ CREATE: Этап добавлен с ID=" + a.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение этапа согласования")
    void testRead() throws AppException {
        String uniqueComment = "test_approval_read_" + System.currentTimeMillis();
        DocumentApproval a = createApproval(ApprovalStatus.PENDING, uniqueComment);

        dao.addDocumentApproval(a);
        dao.saveToStorage();

        DocumentApproval found = dao.getDocumentApprovalById(a.getId());

        assertNotNull(found);
        assertEquals(1L, found.getDocumentId());
        assertEquals(1L, found.getApproverId());
        assertEquals(ApprovalStatus.PENDING, found.getStatus());
        System.out.println("✅ READ: Этап с ID=" + found.getId() + " прочитан.");
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление этапа согласования")
    void testUpdate() throws AppException {
        String uniqueComment = "test_approval_update_" + System.currentTimeMillis();
        DocumentApproval a = createApproval(ApprovalStatus.PENDING, uniqueComment);

        dao.addDocumentApproval(a);
        dao.saveToStorage();

        a.setStatus(ApprovalStatus.APPROVED);
        a.setComment(uniqueComment + "_UPDATED");
        a.setDecidedAt(LocalDateTime.now());

        dao.updateDocumentApproval(a);
        dao.saveToStorage();

        DocumentApproval updated = dao.getDocumentApprovalById(a.getId());
        assertEquals(ApprovalStatus.APPROVED, updated.getStatus());
        assertEquals(uniqueComment + "_UPDATED", updated.getComment());
        System.out.println("✅ UPDATE: Этап с ID=" + a.getId() + " обновлён.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление этапа согласования")
    void testDelete() throws AppException {
        String uniqueComment = "test_approval_delete_" + System.currentTimeMillis();
        DocumentApproval a = createApproval(ApprovalStatus.PENDING, uniqueComment);

        dao.addDocumentApproval(a);
        dao.saveToStorage();

        Long idToDelete = a.getId();
        int beforeCount = dao.getAllDocumentApprovals().size();


        dao.deleteDocumentApproval(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllDocumentApprovals().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getDocumentApprovalById(idToDelete));
        System.out.println("✅ DELETE: Этап с ID=" + idToDelete + " удалён. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllDocumentApprovals().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("Финальное количество этапов: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты DocumentApproval завершены!");
    }
}