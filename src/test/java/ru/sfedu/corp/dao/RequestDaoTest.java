package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Request;
import ru.sfedu.corp.beans.RequestType;
import ru.sfedu.corp.exception.AppException;

public class RequestDaoTest {

    private AbstractRequestDao requestDao;

    @BeforeEach
    void setUp() {
        requestDao = new AbstractRequestDao() {};
    }

    @Test
    @DisplayName("Тест добавления запроса")
    void testAddRequest() {
        Request req = new Request();
        req.setType(RequestType.VACATION);
        req.setTitle("Заявление на отпуск");
        assertDoesNotThrow(() -> requestDao.addRequest(req));
        assertNotNull(req.getId());
    }

    @Test
    @DisplayName("Тест поиска запросов по типу")
    void testFindRequestsByType() throws AppException {
        Request req1 = new Request();
        req1.setType(RequestType.VACATION);
        req1.setTitle("Отпуск 1");
        requestDao.addRequest(req1);

        Request req2 = new Request();
        req2.setType(RequestType.SICK_LEAVE);
        req2.setTitle("Больничный");
        requestDao.addRequest(req2);

        var vacations = requestDao.findRequestsByType(RequestType.VACATION);
        assertEquals(1, vacations.size());
    }
}