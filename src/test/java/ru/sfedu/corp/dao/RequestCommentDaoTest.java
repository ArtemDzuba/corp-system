package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.RequestComment;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;

public class RequestCommentDaoTest {

    private AbstractRequestCommentDao commentDao;

    @BeforeEach
    void setUp() {
        commentDao = new AbstractRequestCommentDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление комментария")
    void testAddRequestComment() {
        RequestComment comment = new RequestComment();
        comment.setText("Нужно больше информации");
        comment.setCreatedAt(LocalDateTime.now());
        comment.setRequestId(1L);
        comment.setAuthorId(1L);

        assertDoesNotThrow(() -> commentDao.addRequestComment(comment));
        assertNotNull(comment.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких комментариев")
    void testAddMultipleComments() throws AppException {
        RequestComment c1 = new RequestComment();
        c1.setText("Комментарий 1");
        c1.setCreatedAt(LocalDateTime.now());
        c1.setRequestId(1L);
        c1.setAuthorId(1L);
        commentDao.addRequestComment(c1);

        RequestComment c2 = new RequestComment();
        c2.setText("Комментарий 2");
        c2.setCreatedAt(LocalDateTime.now());
        c2.setRequestId(1L);
        c2.setAuthorId(2L);
        commentDao.addRequestComment(c2);

        RequestComment c3 = new RequestComment();
        c3.setText("Комментарий 3");
        c3.setCreatedAt(LocalDateTime.now());
        c3.setRequestId(2L);
        c3.setAuthorId(1L);
        commentDao.addRequestComment(c3);

        List<RequestComment> all = commentDao.getAllRequestComments();
        assertEquals(3, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: получение комментария по ID")
    void testGetRequestCommentById() throws AppException {
        RequestComment comment = new RequestComment();
        comment.setText("Тестовый комментарий");
        comment.setCreatedAt(LocalDateTime.now());
        comment.setRequestId(1L);
        comment.setAuthorId(1L);
        commentDao.addRequestComment(comment);

        RequestComment found = commentDao.getRequestCommentById(comment.getId());
        assertEquals("Тестовый комментарий", found.getText());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех комментариев")
    void testGetAllRequestComments() throws AppException {
        RequestComment c1 = new RequestComment();
        c1.setText("Комментарий 1");
        c1.setCreatedAt(LocalDateTime.now());
        c1.setRequestId(1L);
        c1.setAuthorId(1L);
        commentDao.addRequestComment(c1);

        RequestComment c2 = new RequestComment();
        c2.setText("Комментарий 2");
        c2.setCreatedAt(LocalDateTime.now());
        c2.setRequestId(1L);
        c2.setAuthorId(2L);
        commentDao.addRequestComment(c2);

        List<RequestComment> all = commentDao.getAllRequestComments();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск комментариев к заявке")
    void testFindCommentsByRequest() throws AppException {
        Long requestId = 1L;

        RequestComment c1 = new RequestComment();
        c1.setText("Комментарий к заявке 1");
        c1.setCreatedAt(LocalDateTime.now());
        c1.setRequestId(requestId);
        c1.setAuthorId(1L);
        commentDao.addRequestComment(c1);

        RequestComment c2 = new RequestComment();
        c2.setText("Ещё один комментарий к заявке 1");
        c2.setCreatedAt(LocalDateTime.now());
        c2.setRequestId(requestId);
        c2.setAuthorId(2L);
        commentDao.addRequestComment(c2);

        RequestComment c3 = new RequestComment();
        c3.setText("Комментарий к другой заявке");
        c3.setCreatedAt(LocalDateTime.now());
        c3.setRequestId(2L); // Другая заявка
        c3.setAuthorId(1L);
        commentDao.addRequestComment(c3);

        List<RequestComment> requestComments = commentDao.findCommentsByRequest(requestId);
        assertEquals(2, requestComments.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск комментариев автора")
    void testFindCommentsByAuthor() throws AppException {
        Long authorId = 1L;

        RequestComment c1 = new RequestComment();
        c1.setText("Комментарий от автора 1");
        c1.setCreatedAt(LocalDateTime.now());
        c1.setRequestId(1L);
        c1.setAuthorId(authorId);
        commentDao.addRequestComment(c1);

        RequestComment c2 = new RequestComment();
        c2.setText("Ещё один комментарий от автора 1");
        c2.setCreatedAt(LocalDateTime.now());
        c2.setRequestId(2L);
        c2.setAuthorId(authorId);
        commentDao.addRequestComment(c2);

        RequestComment c3 = new RequestComment();
        c3.setText("Комментарий от другого автора");
        c3.setCreatedAt(LocalDateTime.now());
        c3.setRequestId(1L);
        c3.setAuthorId(2L); // Другой автор
        commentDao.addRequestComment(c3);

        List<RequestComment> authorComments = commentDao.findCommentsByAuthor(authorId);
        assertEquals(2, authorComments.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление комментария")
    void testUpdateRequestComment() throws AppException {
        RequestComment comment = new RequestComment();
        comment.setText("Старый текст");
        comment.setCreatedAt(LocalDateTime.now());
        comment.setRequestId(1L);
        comment.setAuthorId(1L);
        commentDao.addRequestComment(comment);

        comment.setText("Новый текст");
        assertDoesNotThrow(() -> commentDao.updateRequestComment(comment));

        RequestComment updated = commentDao.getRequestCommentById(comment.getId());
        assertEquals("Новый текст", updated.getText());
    }

    @Test
    @DisplayName("Позитивный тест: удаление комментария")
    void testDeleteRequestComment() throws AppException {
        RequestComment comment = new RequestComment();
        comment.setText("Для удаления");
        comment.setCreatedAt(LocalDateTime.now());
        comment.setRequestId(1L);
        comment.setAuthorId(1L);
        commentDao.addRequestComment(comment);

        Long commentId = comment.getId();
        assertDoesNotThrow(() -> commentDao.deleteRequestComment(commentId));
        assertThrows(AppException.class, () -> commentDao.getRequestCommentById(commentId));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего комментария по ID")
    void testGetRequestCommentByIdNotFound() {
        assertThrows(AppException.class, () -> commentDao.getRequestCommentById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск комментариев несуществующей заявки")
    void testFindCommentsByRequestNotFound() throws AppException {
        List<RequestComment> comments = commentDao.findCommentsByRequest(999);
        assertEquals(0, comments.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: поиск комментариев несуществующего автора")
    void testFindCommentsByAuthorNotFound() throws AppException {
        List<RequestComment> comments = commentDao.findCommentsByAuthor(999);
        assertEquals(0, comments.size());
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего комментария")
    void testUpdateNonExistentComment() {
        RequestComment comment = new RequestComment();
        comment.setId(999L);
        comment.setText("Фейковый");

        assertThrows(AppException.class, () -> commentDao.updateRequestComment(comment));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего комментария")
    void testDeleteNonExistentComment() {
        assertThrows(AppException.class, () -> commentDao.deleteRequestComment(999));
    }
}