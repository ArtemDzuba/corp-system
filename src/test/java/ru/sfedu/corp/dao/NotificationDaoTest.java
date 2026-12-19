package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Notification;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;

public class NotificationDaoTest {

    private AbstractNotificationDao notificationDao;

    @BeforeEach
    void setUp() {
        notificationDao = new AbstractNotificationDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление уведомления")
    void testAddNotification() {
        Notification notification = new Notification();
        notification.setType("INFO");
        notification.setTitle("Новое сообщение");
        notification.setMessage("У вас новое уведомление");
        notification.setRead(false);
        notification.setRelatedEntityType("Document");
        notification.setRelatedEntityId(1L);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRecipientId(1L);

        assertDoesNotThrow(() -> notificationDao.addNotification(notification));
        assertNotNull(notification.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких уведомлений")
    void testAddMultipleNotifications() throws AppException {
        Notification n1 = new Notification();
        n1.setType("INFO");
        n1.setTitle("Уведомление 1");
        n1.setMessage("Сообщение 1");
        n1.setRead(false);
        n1.setCreatedAt(LocalDateTime.now());
        n1.setRecipientId(1L);
        notificationDao.addNotification(n1);

        Notification n2 = new Notification();
        n2.setType("WARNING");
        n2.setTitle("Уведомление 2");
        n2.setMessage("Сообщение 2");
        n2.setRead(true);
        n2.setCreatedAt(LocalDateTime.now());
        n2.setRecipientId(2L);
        notificationDao.addNotification(n2);

        Notification n3 = new Notification();
        n3.setType("ERROR");
        n3.setTitle("Уведомление 3");
        n3.setMessage("Сообщение 3");
        n3.setRead(false);
        n3.setCreatedAt(LocalDateTime.now());
        n3.setRecipientId(1L);
        notificationDao.addNotification(n3);

        List<Notification> all = notificationDao.getAllNotifications();
        assertEquals(3, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: получение уведомления по ID")
    void testGetNotificationById() throws AppException {
        Notification notification = new Notification();
        notification.setType("INFO");
        notification.setTitle("Тестовое уведомление");
        notification.setMessage("Тест");
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRecipientId(1L);
        notificationDao.addNotification(notification);

        Notification found = notificationDao.getNotificationById(notification.getId());
        assertEquals("Тестовое уведомление", found.getTitle());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех уведомлений")
    void testGetAllNotifications() throws AppException {
        Notification n1 = new Notification();
        n1.setType("INFO");
        n1.setTitle("Уведомление 1");
        n1.setMessage("Сообщение 1");
        n1.setRead(false);
        n1.setCreatedAt(LocalDateTime.now());
        n1.setRecipientId(1L);
        notificationDao.addNotification(n1);

        Notification n2 = new Notification();
        n2.setType("WARNING");
        n2.setTitle("Уведомление 2");
        n2.setMessage("Сообщение 2");
        n2.setRead(true);
        n2.setCreatedAt(LocalDateTime.now());
        n2.setRecipientId(1L);
        notificationDao.addNotification(n2);

        List<Notification> all = notificationDao.getAllNotifications();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск уведомлений по статусу прочтения")
    void testFindNotificationsByReadStatus() throws AppException {
        Notification n1 = new Notification();
        n1.setType("INFO");
        n1.setTitle("Непрочитанное 1");
        n1.setMessage("Сообщение");
        n1.setRead(false);
        n1.setCreatedAt(LocalDateTime.now());
        n1.setRecipientId(1L);
        notificationDao.addNotification(n1);

        Notification n2 = new Notification();
        n2.setType("INFO");
        n2.setTitle("Прочитанное");
        n2.setMessage("Сообщение");
        n2.setRead(true);
        n2.setCreatedAt(LocalDateTime.now());
        n2.setRecipientId(1L);
        notificationDao.addNotification(n2);

        Notification n3 = new Notification();
        n3.setType("WARNING");
        n3.setTitle("Непрочитанное 2");
        n3.setMessage("Сообщение");
        n3.setRead(false);
        n3.setCreatedAt(LocalDateTime.now());
        n3.setRecipientId(1L);
        notificationDao.addNotification(n3);

        List<Notification> unread = notificationDao.findNotificationsByReadStatus(false);
        assertEquals(2, unread.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск уведомлений получателя")
    void testFindNotificationsByRecipient() throws AppException {
        Long recipientId = 1L;

        Notification n1 = new Notification();
        n1.setType("INFO");
        n1.setTitle("Уведомление для пользователя 1");
        n1.setMessage("Сообщение 1");
        n1.setRead(false);
        n1.setCreatedAt(LocalDateTime.now());
        n1.setRecipientId(recipientId);
        notificationDao.addNotification(n1);

        Notification n2 = new Notification();
        n2.setType("WARNING");
        n2.setTitle("Ещё одно для пользователя 1");
        n2.setMessage("Сообщение 2");
        n2.setRead(true);
        n2.setCreatedAt(LocalDateTime.now());
        n2.setRecipientId(recipientId);
        notificationDao.addNotification(n2);

        Notification n3 = new Notification();
        n3.setType("INFO");
        n3.setTitle("Уведомление для другого пользователя");
        n3.setMessage("Сообщение 3");
        n3.setRead(false);
        n3.setCreatedAt(LocalDateTime.now());
        n3.setRecipientId(2L); // Другой получатель
        notificationDao.addNotification(n3);

        List<Notification> recipientNotifications = notificationDao.findNotificationsByRecipient(recipientId);
        assertEquals(2, recipientNotifications.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление уведомления")
    void testUpdateNotification() throws AppException {
        Notification notification = new Notification();
        notification.setType("INFO");
        notification.setTitle("Старый заголовок");
        notification.setMessage("Сообщение");
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRecipientId(1L);
        notificationDao.addNotification(notification);

        notification.setTitle("Новый заголовок");
        notification.setRead(true);
        notification.setReadAt(LocalDateTime.now());
        assertDoesNotThrow(() -> notificationDao.updateNotification(notification));

        Notification updated = notificationDao.getNotificationById(notification.getId());
        assertEquals("Новый заголовок", updated.getTitle());
        assertTrue(updated.getRead());
    }

    @Test
    @DisplayName("Позитивный тест: удаление уведомления")
    void testDeleteNotification() throws AppException {
        Notification notification = new Notification();
        notification.setType("INFO");
        notification.setTitle("Для удаления");
        notification.setMessage("Сообщение");
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRecipientId(1L);
        notificationDao.addNotification(notification);

        Long notificationId = notification.getId();
        assertDoesNotThrow(() -> notificationDao.deleteNotification(notificationId));
        assertThrows(AppException.class, () -> notificationDao.getNotificationById(notificationId));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего уведомления по ID")
    void testGetNotificationByIdNotFound() {
        assertThrows(AppException.class, () -> notificationDao.getNotificationById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск уведомлений несуществующего получателя")
    void testFindNotificationsByRecipientNotFound() throws AppException {
        List<Notification> notifications = notificationDao.findNotificationsByRecipient(999);
        assertEquals(0, notifications.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего уведомления")
    void testUpdateNonExistentNotification() {
        Notification notification = new Notification();
        notification.setId(999L);
        notification.setType("INFO");
        notification.setTitle("Фейковое");
        notification.setMessage("Сообщение");
        notification.setRead(false);

        assertThrows(AppException.class, () -> notificationDao.updateNotification(notification));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего уведомления")
    void testDeleteNonExistentNotification() {
        assertThrows(AppException.class, () -> notificationDao.deleteNotification(999));
    }
}