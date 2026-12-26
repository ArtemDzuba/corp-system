package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.RequestComment;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RequestCommentDaoIntegrationTest {

    private static final String CSV_FILE = "data/request_comments.csv";
    private static final String XML_FILE = "data/request_comments.xml";

    private static RequestCommentDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<RequestComment> csvProvider;
    private static XmlDataProvider<RequestComment> xmlProvider;
    private static JdbcDataProvider<RequestComment> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new RequestCommentDao();

        Properties config = new Properties();
        try (InputStream in = RequestCommentDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, RequestComment.class, "requestId", "authorId", "text", "createdAt");
        xmlProvider = new XmlDataProvider<>(XML_FILE, RequestComment.class);

        RequestCommentDaoJdbc jdbcDao = new RequestCommentDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "request_comment");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено комментариев: " + dao.getAllRequestComments().size());
    }

    private RequestComment createComment(String uniqueText) {
        RequestComment c = new RequestComment();
        c.setRequestId(1L);
        c.setAuthorId(1L);
        c.setText(uniqueText);
        c.setCreatedAt(LocalDateTime.now());
        return c;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление комментария")
    void testCreate() throws AppException {
        String uniqueText = "test_comment_create_" + System.currentTimeMillis();
        RequestComment comment = createComment(uniqueText);

        int beforeCount = dao.getAllRequestComments().size();
        dao.addRequestComment(comment);
        dao.saveToStorage();
        int afterCount = dao.getAllRequestComments().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(comment.getId());
        System.out.println("✅ CREATE: Комментарий добавлен с ID=" + comment.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение комментария")
    void testRead() throws AppException {
        String uniqueText = "test_comment_read_" + System.currentTimeMillis();
        RequestComment comment = createComment(uniqueText);

        dao.addRequestComment(comment);
        dao.saveToStorage();

        RequestComment found = dao.getRequestCommentById(comment.getId());

        assertNotNull(found);
        assertEquals(uniqueText, found.getText());
        assertEquals(1L, found.getAuthorId());
        System.out.println("✅ READ: Комментарий с ID=" + found.getId() + " прочитан.");
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление комментария")
    void testUpdate() throws AppException {
        String uniqueText = "test_comment_update_" + System.currentTimeMillis();
        RequestComment comment = createComment(uniqueText);

        dao.addRequestComment(comment);
        dao.saveToStorage();

        comment.setText(uniqueText + "_UPDATED");
        comment.setCreatedAt(LocalDateTime.now());

        dao.updateRequestComment(comment);
        dao.saveToStorage();

        RequestComment updated = dao.getRequestCommentById(comment.getId());
        assertEquals(uniqueText + "_UPDATED", updated.getText());
        System.out.println("✅ UPDATE: Комментарий с ID=" + comment.getId() + " обновлён.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление комментария")
    void testDelete() throws AppException {
        String uniqueText = "test_comment_delete_" + System.currentTimeMillis();
        RequestComment comment = createComment(uniqueText);

        dao.addRequestComment(comment);
        dao.saveToStorage();

        Long idToDelete = comment.getId();
        int beforeCount = dao.getAllRequestComments().size();

        dao.deleteRequestComment(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllRequestComments().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getRequestCommentById(idToDelete));
        System.out.println("✅ DELETE: Комментарий с ID=" + idToDelete + " удалён. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllRequestComments().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("📁 Финальное количество комментариев: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("📁 Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты RequestComment завершены!");
    }
}