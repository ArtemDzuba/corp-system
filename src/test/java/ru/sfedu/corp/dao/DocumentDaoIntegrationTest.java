package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentStatus;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DocumentDaoIntegrationTest {

    private static final String CSV_FILE = "data/documents.csv";
    private static final String XML_FILE = "data/documents.xml";

    private static DocumentDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<Document> csvProvider;
    private static XmlDataProvider<Document> xmlProvider;
    private static JdbcDataProvider<Document> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new DocumentDao();

        Properties config = new Properties();
        try (InputStream in = DocumentDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, Document.class,
                "title", "type", "status", "template", "archived", "fileUrl",
                "ownerId", "createdById", "comment", "signature", "signedAt",
                "createdAt", "updatedAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, Document.class);

        DocumentDaoJdbc jdbcDao = new DocumentDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "document");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено документов: " + dao.getAllDocuments().size());
    }

    private Document createDocument(String uniqueTitle, String type, DocumentStatus status) {
        Document doc = new Document();
        doc.setTitle(uniqueTitle);
        doc.setType(type);
        doc.setStatus(status);
        doc.setTemplate(false);
        doc.setArchived(false);
        doc.setFileUrl("/docs/" + uniqueTitle + ".pdf");
        doc.setOwnerId(1L);
        doc.setCreatedById(1L);
        doc.setComment("Тестовый документ");
        doc.setSignature("DIGITAL_SIGN_" + uniqueTitle);
        doc.setSignedAt(LocalDateTime.now());
        doc.setCreatedAt(LocalDateTime.now());
        doc.setUpdatedAt(LocalDateTime.now());
        return doc;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление документа со ВСЕМИ полями")
    void testCreate() throws AppException {
        String uniqueTitle = "test_doc_create_" + System.currentTimeMillis();
        Document doc = createDocument(uniqueTitle, "ORDER", DocumentStatus.DRAFT);

        int beforeCount = dao.getAllDocuments().size();
        dao.addDocument(doc);
        dao.saveToStorage();
        int afterCount = dao.getAllDocuments().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(doc.getId());
        System.out.println("✅ CREATE: Документ '" + uniqueTitle + "' добавлен с ID=" + doc.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение документа из хранилищ")
    void testRead() throws AppException {
        String uniqueTitle = "test_doc_read_" + System.currentTimeMillis();
        Document doc = createDocument(uniqueTitle, "CONTRACT", DocumentStatus.DRAFT);

        dao.addDocument(doc);
        dao.saveToStorage();

        Document found = dao.getDocumentById(doc.getId());

        assertNotNull(found);
        assertEquals(uniqueTitle, found.getTitle());
        assertEquals("CONTRACT", found.getType());
        assertNotNull(found.getFileUrl());
        assertNotNull(found.getSignature());
        System.out.println("✅ READ: Документ '" + uniqueTitle + "' прочитан с ID=" + found.getId());
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление документа")
    void testUpdate() throws AppException {
        String uniqueTitle = "test_doc_update_" + System.currentTimeMillis();
        Document doc = createDocument(uniqueTitle, "ORDER", DocumentStatus.DRAFT);

        dao.addDocument(doc);
        dao.saveToStorage();

        doc.setTitle(uniqueTitle + "_UPDATED");
        doc.setStatus(DocumentStatus.APPROVED);
        doc.setComment("Обновлён в тесте");
        doc.setUpdatedAt(LocalDateTime.now());

        dao.updateDocument(doc);
        dao.saveToStorage();

        Document updatedDoc = dao.getDocumentById(doc.getId());
        assertEquals(DocumentStatus.APPROVED, updatedDoc.getStatus());
        assertEquals("Обновлён в тесте", updatedDoc.getComment());
        System.out.println("✅ UPDATE: Документ с ID=" + doc.getId() + " обновлён.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление документа")
    void testDelete() throws AppException {
        String uniqueTitle = "test_doc_delete_" + System.currentTimeMillis();
        Document doc = createDocument(uniqueTitle, "ORDER", DocumentStatus.DRAFT);

        dao.addDocument(doc);
        dao.saveToStorage();

        Long idToDelete = doc.getId();
        int beforeCount = dao.getAllDocuments().size();

        dao.deleteDocument(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllDocuments().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getDocumentById(idToDelete));
        System.out.println("✅ DELETE: Документ с ID=" + idToDelete + " удалён. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllDocuments().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("Финальное количество документов: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты Document завершены!");
    }
}