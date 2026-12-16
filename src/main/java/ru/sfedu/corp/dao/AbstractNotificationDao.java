package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Notification;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractNotificationDao {
    private static final Logger log = LogManager.getLogger(AbstractNotificationDao.class);
    protected List<Notification> notifications = new ArrayList<>();
    private int nextId = 1;

    public void addNotification(Notification notification) throws AppException {
        try {
            log.debug("AbstractNotificationDao.addNotification: добавление уведомления");
            if (notification.getId() == null) {
                notification.setId(nextId++);
            }
            notifications.add(notification);
            log.info("AbstractNotificationDao.addNotification: уведомление добавлено с ID=" + notification.getId());
        } catch (Exception e) {
            log.error("AbstractNotificationDao.addNotification: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить уведомление", e);
        }
    }

    public Notification getNotificationById(Integer id) throws AppException {
        log.debug("AbstractNotificationDao.getNotificationById: поиск по ID=" + id);
        for (Notification n : notifications) {
            if (n.getId() != null && n.getId().equals(id)) {
                return n;
            }
        }
        throw new AppException("Уведомление с ID=" + id + " не найдено");
    }

    public List<Notification> getAllNotifications() throws AppException {
        log.debug("AbstractNotificationDao.getAllNotifications: получение всех уведомлений");
        return new ArrayList<>(notifications);
    }

    public List<Notification> findNotificationsByReadStatus(Boolean read) throws AppException {
        log.debug("AbstractNotificationDao.findNotificationsByReadStatus: поиск уведомлений read=" + read);
        List<Notification> result = new ArrayList<>();
        for (Notification n : notifications) {
            if (n.getRead() != null && n.getRead().equals(read)) {
                result.add(n);
            }
        }
        return result;
    }

    public List<Notification> findNotificationsByRecipient(Integer recipientId) throws AppException {
        log.debug("AbstractNotificationDao.findNotificationsByRecipient: поиск уведомлений получателя ID=" + recipientId);
        List<Notification> result = new ArrayList<>();
        for (Notification n : notifications) {
            if (n.getRecipientId() != null && n.getRecipientId().equals(recipientId)) {
                result.add(n);
            }
        }
        return result;
    }

    public void updateNotification(Notification notification) throws AppException {
        log.debug("AbstractNotificationDao.updateNotification: обновление уведомления ID=" + notification.getId());
        for (int i = 0; i < notifications.size(); i++) {
            if (notifications.get(i).getId() != null && notifications.get(i).getId().equals(notification.getId())) {
                notifications.set(i, notification);
                log.info("AbstractNotificationDao.updateNotification: уведомление обновлено");
                return;
            }
        }
        throw new AppException("Уведомление с ID=" + notification.getId() + " не найдено для обновления");
    }

    public void deleteNotification(Integer id) throws AppException {
        log.debug("AbstractNotificationDao.deleteNotification: удаление уведомления ID=" + id);
        for (int i = 0; i < notifications.size(); i++) {
            if (notifications.get(i).getId() != null && notifications.get(i).getId().equals(id)) {
                notifications.remove(i);
                log.info("AbstractNotificationDao.deleteNotification: уведомление удалено");
                return;
            }
        }
        throw new AppException("Уведомление с ID=" + id + " не найдено для удаления");
    }
}