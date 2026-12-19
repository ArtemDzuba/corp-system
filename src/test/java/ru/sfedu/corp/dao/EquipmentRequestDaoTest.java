package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.EquipmentRequest;
import ru.sfedu.corp.beans.EquipmentRequestKind;
import ru.sfedu.corp.beans.EquipmentRequestStatus;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;

public class EquipmentRequestDaoTest {

    private AbstractEquipmentRequestDao requestDao;

    @BeforeEach
    void setUp() {
        requestDao = new AbstractEquipmentRequestDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление заявки на оборудование")
    void testAddEquipmentRequest() {
        EquipmentRequest request = new EquipmentRequest();
        request.setKind(EquipmentRequestKind.REPAIR);
        request.setDescription("Не работает клавиатура");
        request.setStatus(EquipmentRequestStatus.NEW);
        request.setCreatedAt(LocalDateTime.now());
        request.setEquipmentId(1L);
        request.setAuthorId(1L);

        assertDoesNotThrow(() -> requestDao.addEquipmentRequest(request));
        assertNotNull(request.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких заявок")
    void testAddMultipleEquipmentRequests() throws AppException {
        EquipmentRequest r1 = new EquipmentRequest();
        r1.setKind(EquipmentRequestKind.REPAIR);
        r1.setDescription("Ремонт 1");
        r1.setStatus(EquipmentRequestStatus.NEW);
        r1.setCreatedAt(LocalDateTime.now());
        r1.setEquipmentId(1L);
        r1.setAuthorId(1L);
        requestDao.addEquipmentRequest(r1);

        EquipmentRequest r2 = new EquipmentRequest();
        r2.setKind(EquipmentRequestKind.REPLACEMENT);
        r2.setDescription("Замена 1");
        r2.setStatus(EquipmentRequestStatus.IN_REVIEW);
        r2.setCreatedAt(LocalDateTime.now());
        r2.setEquipmentId(2L);
        r2.setAuthorId(1L);
        requestDao.addEquipmentRequest(r2);

        EquipmentRequest r3 = new EquipmentRequest();
        r3.setKind(EquipmentRequestKind.REPAIR);
        r3.setDescription("Ремонт 2");
        r3.setStatus(EquipmentRequestStatus.NEW);
        r3.setCreatedAt(LocalDateTime.now());
        r3.setEquipmentId(1L);
        r3.setAuthorId(2L);
        requestDao.addEquipmentRequest(r3);

        List<EquipmentRequest> all = requestDao.getAllEquipmentRequests();
        assertEquals(3, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: получение заявки по ID")
    void testGetEquipmentRequestById() throws AppException {
        EquipmentRequest request = new EquipmentRequest();
        request.setKind(EquipmentRequestKind.REPAIR);
        request.setDescription("Тестовая заявка");
        request.setStatus(EquipmentRequestStatus.NEW);
        request.setCreatedAt(LocalDateTime.now());
        request.setEquipmentId(1L);
        request.setAuthorId(1L);
        requestDao.addEquipmentRequest(request);

        EquipmentRequest found = requestDao.getEquipmentRequestById(request.getId());
        assertEquals("Тестовая заявка", found.getDescription());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех заявок")
    void testGetAllEquipmentRequests() throws AppException {
        EquipmentRequest r1 = new EquipmentRequest();
        r1.setKind(EquipmentRequestKind.REPAIR);
        r1.setDescription("Заявка 1");
        r1.setStatus(EquipmentRequestStatus.NEW);
        r1.setCreatedAt(LocalDateTime.now());
        r1.setEquipmentId(1L);
        r1.setAuthorId(1L);
        requestDao.addEquipmentRequest(r1);

        EquipmentRequest r2 = new EquipmentRequest();
        r2.setKind(EquipmentRequestKind.REPLACEMENT);
        r2.setDescription("Заявка 2");
        r2.setStatus(EquipmentRequestStatus.APPROVED);
        r2.setCreatedAt(LocalDateTime.now());
        r2.setEquipmentId(2L);
        r2.setAuthorId(2L);
        requestDao.addEquipmentRequest(r2);

        List<EquipmentRequest> all = requestDao.getAllEquipmentRequests();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск заявок по статусу")
    void testFindEquipmentRequestsByStatus() throws AppException {
        EquipmentRequest r1 = new EquipmentRequest();
        r1.setKind(EquipmentRequestKind.REPAIR);
        r1.setDescription("Новая заявка");
        r1.setStatus(EquipmentRequestStatus.NEW);
        r1.setCreatedAt(LocalDateTime.now());
        r1.setEquipmentId(1L);
        r1.setAuthorId(1L);
        requestDao.addEquipmentRequest(r1);

        EquipmentRequest r2 = new EquipmentRequest();
        r2.setKind(EquipmentRequestKind.REPLACEMENT);
        r2.setDescription("На рассмотрении");
        r2.setStatus(EquipmentRequestStatus.IN_REVIEW);
        r2.setCreatedAt(LocalDateTime.now());
        r2.setEquipmentId(2L);
        r2.setAuthorId(1L);
        requestDao.addEquipmentRequest(r2);

        EquipmentRequest r3 = new EquipmentRequest();
        r3.setKind(EquipmentRequestKind.REPAIR);
        r3.setDescription("Ещё новая");
        r3.setStatus(EquipmentRequestStatus.NEW);
        r3.setCreatedAt(LocalDateTime.now());
        r3.setEquipmentId(3L);
        r3.setAuthorId(2L);
        requestDao.addEquipmentRequest(r3);

        List<EquipmentRequest> newRequests = requestDao.findEquipmentRequestsByStatus(EquipmentRequestStatus.NEW);
        assertEquals(2, newRequests.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск заявок по оборудованию")
    void testFindRequestsByEquipment() throws AppException {
        Long equipmentId = 1L;

        EquipmentRequest r1 = new EquipmentRequest();
        r1.setKind(EquipmentRequestKind.REPAIR);
        r1.setDescription("Заявка на оборудование 1");
        r1.setStatus(EquipmentRequestStatus.NEW);
        r1.setCreatedAt(LocalDateTime.now());
        r1.setEquipmentId(equipmentId);
        r1.setAuthorId(1L);
        requestDao.addEquipmentRequest(r1);

        EquipmentRequest r2 = new EquipmentRequest();
        r2.setKind(EquipmentRequestKind.REPLACEMENT);
        r2.setDescription("Ещё заявка на оборудование 1");
        r2.setStatus(EquipmentRequestStatus.IN_REVIEW);
        r2.setCreatedAt(LocalDateTime.now());
        r2.setEquipmentId(equipmentId);
        r2.setAuthorId(2L);
        requestDao.addEquipmentRequest(r2);

        EquipmentRequest r3 = new EquipmentRequest();
        r3.setKind(EquipmentRequestKind.REPAIR);
        r3.setDescription("Заявка на другое оборудование");
        r3.setStatus(EquipmentRequestStatus.NEW);
        r3.setCreatedAt(LocalDateTime.now());
        r3.setEquipmentId(2L); // Другое оборудование
        r3.setAuthorId(1L);
        requestDao.addEquipmentRequest(r3);

        List<EquipmentRequest> equipmentRequests = requestDao.findRequestsByEquipment(equipmentId);
        assertEquals(2, equipmentRequests.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск заявок по автору")
    void testFindRequestsByAuthor() throws AppException {
        Long authorId = 1L;

        EquipmentRequest r1 = new EquipmentRequest();
        r1.setKind(EquipmentRequestKind.REPAIR);
        r1.setDescription("Заявка от автора 1");
        r1.setStatus(EquipmentRequestStatus.NEW);
        r1.setCreatedAt(LocalDateTime.now());
        r1.setEquipmentId(1L);
        r1.setAuthorId(authorId);
        requestDao.addEquipmentRequest(r1);

        EquipmentRequest r2 = new EquipmentRequest();
        r2.setKind(EquipmentRequestKind.REPLACEMENT);
        r2.setDescription("Ещё заявка от автора 1");
        r2.setStatus(EquipmentRequestStatus.APPROVED);
        r2.setCreatedAt(LocalDateTime.now());
        r2.setEquipmentId(2L);
        r2.setAuthorId(authorId);
        requestDao.addEquipmentRequest(r2);

        EquipmentRequest r3 = new EquipmentRequest();
        r3.setKind(EquipmentRequestKind.REPAIR);
        r3.setDescription("Заявка от другого автора");
        r3.setStatus(EquipmentRequestStatus.NEW);
        r3.setCreatedAt(LocalDateTime.now());
        r3.setEquipmentId(1L);
        r3.setAuthorId(2L); // Другой автор
        requestDao.addEquipmentRequest(r3);

        List<EquipmentRequest> authorRequests = requestDao.findRequestsByAuthor(authorId);
        assertEquals(2, authorRequests.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление заявки")
    void testUpdateEquipmentRequest() throws AppException {
        EquipmentRequest request = new EquipmentRequest();
        request.setKind(EquipmentRequestKind.REPAIR);
        request.setDescription("Старое описание");
        request.setStatus(EquipmentRequestStatus.NEW);
        request.setCreatedAt(LocalDateTime.now());
        request.setEquipmentId(1L);
        request.setAuthorId(1L);
        requestDao.addEquipmentRequest(request);

        request.setDescription("Новое описание");
        request.setStatus(EquipmentRequestStatus.IN_REVIEW);
        assertDoesNotThrow(() -> requestDao.updateEquipmentRequest(request));

        EquipmentRequest updated = requestDao.getEquipmentRequestById(request.getId());
        assertEquals("Новое описание", updated.getDescription());
        assertEquals(EquipmentRequestStatus.IN_REVIEW, updated.getStatus());
    }

    @Test
    @DisplayName("Позитивный тест: удаление заявки")
    void testDeleteEquipmentRequest() throws AppException {
        EquipmentRequest request = new EquipmentRequest();
        request.setKind(EquipmentRequestKind.REPAIR);
        request.setDescription("Для удаления");
        request.setStatus(EquipmentRequestStatus.NEW);
        request.setCreatedAt(LocalDateTime.now());
        request.setEquipmentId(1L);
        request.setAuthorId(1L);
        requestDao.addEquipmentRequest(request);

        Long requestId = request.getId();
        assertDoesNotThrow(() -> requestDao.deleteEquipmentRequest(requestId));
        assertThrows(AppException.class, () -> requestDao.getEquipmentRequestById(requestId));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующей заявки по ID")
    void testGetEquipmentRequestByIdNotFound() {
        assertThrows(AppException.class, () -> requestDao.getEquipmentRequestById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск заявок несуществующего оборудования")
    void testFindRequestsByEquipmentNotFound() throws AppException {
        List<EquipmentRequest> requests = requestDao.findRequestsByEquipment(999);
        assertEquals(0, requests.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: поиск заявок несуществующего автора")
    void testFindRequestsByAuthorNotFound() throws AppException {
        List<EquipmentRequest> requests = requestDao.findRequestsByAuthor(999);
        assertEquals(0, requests.size());
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующей заявки")
    void testUpdateNonExistentRequest() {
        EquipmentRequest request = new EquipmentRequest();
        request.setId(999L);
        request.setKind(EquipmentRequestKind.REPAIR);
        request.setDescription("Фейковая");
        request.setStatus(EquipmentRequestStatus.NEW);

        assertThrows(AppException.class, () -> requestDao.updateEquipmentRequest(request));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующей заявки")
    void testDeleteNonExistentRequest() {
        assertThrows(AppException.class, () -> requestDao.deleteEquipmentRequest(999));
    }
}