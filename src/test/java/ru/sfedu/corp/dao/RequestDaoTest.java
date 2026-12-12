package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Request;
import ru.sfedu.corp.beans.RequestType;
import ru.sfedu.corp.beans.RequestStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.List;

public class RequestDaoTest {

    private AbstractRequestDao requestDao;

    @BeforeEach
    void setUp() {
        requestDao = new AbstractRequestDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление запроса")
    void testAddRequest() {
        Request req = new Request();
        req.setType(RequestType.VACATION);
        req.setStatus(RequestStatus.DRAFT);
        req.setTitle("Заявление на отпуск");
        assertDoesNotThrow(() -> requestDao.addRequest(req));
        assertNotNull(req.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких запросов")
    void testAddMultipleRequests() throws AppException {
        Request req1 = new Request();
        req1.setType(RequestType.VACATION);
        req1.setStatus(RequestStatus.DRAFT);
        req1.setTitle("Отпуск 1");
        requestDao.addRequest(req1);

        Request req2 = new Request();
        req2.setType(RequestType.SICK_LEAVE);
        req2.setStatus(RequestStatus.SUBMITTED);
        req2.setTitle("Больничный");
        requestDao.addRequest(req2);

        Request req3 = new Request();
        req3.setType(RequestType.BUSINESS_TRIP);
        req3.setStatus(RequestStatus.DRAFT);
        req3.setTitle("Командировка");
        requestDao.addRequest(req3);

        List<Request> all = requestDao.getAllRequests();
        assertEquals(3, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: получение запроса по ID")
    void testGetRequestById() throws AppException {
        Request req = new Request();
        req.setType(RequestType.VACATION);
        req.setStatus(RequestStatus.DRAFT);
        req.setTitle("Отпуск");
        requestDao.addRequest(req);

        Request found = requestDao.getRequestById(req.getId());
        assertEquals("Отпуск", found.getTitle());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех запросов")
    void testGetAllRequests() throws AppException {
        Request req1 = new Request();
        req1.setType(RequestType.VACATION);
        req1.setStatus(RequestStatus.DRAFT);
        req1.setTitle("Отпуск");
        requestDao.addRequest(req1);

        Request req2 = new Request();
        req2.setType(RequestType.SICK_LEAVE);
        req2.setStatus(RequestStatus.DRAFT);
        req2.setTitle("Больничный");
        requestDao.addRequest(req2);

        List<Request> all = requestDao.getAllRequests();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск запросов по типу")
    void testFindRequestsByType() throws AppException {
        Request req1 = new Request();
        req1.setType(RequestType.VACATION);
        req1.setStatus(RequestStatus.DRAFT);
        req1.setTitle("Отпуск 1");
        requestDao.addRequest(req1);

        Request req2 = new Request();
        req2.setType(RequestType.SICK_LEAVE);
        req2.setStatus(RequestStatus.DRAFT);
        req2.setTitle("Больничный");
        requestDao.addRequest(req2);

        Request req3 = new Request();
        req3.setType(RequestType.VACATION);
        req3.setStatus(RequestStatus.DRAFT);
        req3.setTitle("Отпуск 2");
        requestDao.addRequest(req3);

        var vacations = requestDao.findRequestsByType(RequestType.VACATION);
        assertEquals(2, vacations.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск запросов по автору")
    void testFindRequestsByAuthor() throws AppException {
        Integer authorId = 1;

        Request req1 = new Request();
        req1.setType(RequestType.VACATION);
        req1.setStatus(RequestStatus.DRAFT);
        req1.setTitle("Отпуск");
        req1.setAuthorId(authorId);
        requestDao.addRequest(req1);

        Request req2 = new Request();
        req2.setType(RequestType.SICK_LEAVE);
        req2.setStatus(RequestStatus.SUBMITTED);
        req2.setTitle("Больничный");
        req2.setAuthorId(authorId);
        requestDao.addRequest(req2);

        Request req3 = new Request();
        req3.setType(RequestType.BUSINESS_TRIP);
        req3.setStatus(RequestStatus.DRAFT);
        req3.setTitle("Командировка");
        req3.setAuthorId(2); // Другой автор
        requestDao.addRequest(req3);

        List<Request> authorRequests = requestDao.findRequestsByAuthor(authorId);
        assertEquals(2, authorRequests.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление запроса")
    void testUpdateRequest() throws AppException {
        Request req = new Request();
        req.setType(RequestType.VACATION);
        req.setStatus(RequestStatus.DRAFT);
        req.setTitle("Старый заголовок");
        requestDao.addRequest(req);

        req.setTitle("Новый заголовок");
        req.setStatus(RequestStatus.SUBMITTED);
        assertDoesNotThrow(() -> requestDao.updateRequest(req));

        Request updated = requestDao.getRequestById(req.getId());
        assertEquals("Новый заголовок", updated.getTitle());
        assertEquals(RequestStatus.SUBMITTED, updated.getStatus());
    }

    @Test
    @DisplayName("Позитивный тест: удаление запроса")
    void testDeleteRequest() throws AppException {
        Request req = new Request();
        req.setType(RequestType.VACATION);
        req.setStatus(RequestStatus.DRAFT);
        req.setTitle("Для удаления");
        requestDao.addRequest(req);

        Integer reqId = req.getId();
        assertDoesNotThrow(() -> requestDao.deleteRequest(reqId));
        assertThrows(AppException.class, () -> requestDao.getRequestById(reqId));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего запроса по ID")
    void testGetRequestByIdNotFound() {
        assertThrows(AppException.class, () -> requestDao.getRequestById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск запросов несуществующего автора")
    void testFindRequestsByAuthorNotFound() throws AppException {
        List<Request> requests = requestDao.findRequestsByAuthor(999);
        assertEquals(0, requests.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего запроса")
    void testUpdateNonExistentRequest() {
        Request req = new Request();
        req.setId(999);
        req.setType(RequestType.VACATION);
        req.setStatus(RequestStatus.DRAFT);
        req.setTitle("Фейковый");

        assertThrows(AppException.class, () -> requestDao.updateRequest(req));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего запроса")
    void testDeleteNonExistentRequest() {
        assertThrows(AppException.class, () -> requestDao.deleteRequest(999));
    }
}