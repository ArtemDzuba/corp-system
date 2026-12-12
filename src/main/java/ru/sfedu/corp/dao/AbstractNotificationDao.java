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
        try {
            log.debug("AbstractNotificationDao.getNotificationById: поиск по ID=" + id);
            return notifications.stream()
                    .filter(n -> n.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Уведомление с ID=" + id + " не найдено"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractNotificationDao.getNotificationById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска уведомления", e);
        }
    }

    public List<Notification> getAllNotifications() throws AppException {
        try {
            log.debug("AbstractNotificationDao.getAllNotifications: получение всех уведомлений");
            return new ArrayList<>(notifications);
        } catch (Exception e) {
            log.error("AbstractNotificationDao.getAllNotifications: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка уведомлений", e);
        }
    }

    public List<Notification> findNotificationsByReadStatus(Boolean read) throws AppException {
        try {
            log.debug("AbstractNotificationDao.findNotificationsByReadStatus: поиск уведомлений read=" + read);
            return notifications.stream()
                    .filter(n -> n.getRead() != null && n.getRead().equals(read))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractNotificationDao.findNotificationsByReadStatus: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска уведомлений по статусу прочтения", e);
        }
    }

    public List<Notification> findNotificationsByRecipient(Integer recipientId) throws AppException {
        try {
            log.debug("AbstractNotificationDao.findNotificationsByRecipient: поиск уведомлений получателя ID=" + recipientId);
            return notifications.stream()
                    .filter(n -> n.getRecipientId() != null && n.getRecipientId().equals(recipientId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractNotificationDao.findNotificationsByRecipient: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска уведомлений по получателю", e);
        }
    }

    public void updateNotification(Notification notification) throws AppException {
        try {
            log.debug("AbstractNotificationDao.updateNotification: обновление уведомления ID=" + notification.getId());
            boolean updated = false;
            for (int i = 0; i < notifications.size(); i++) {
                if (notifications.get(i).getId().equals(notification.getId())) {
                    notifications.set(i, notification);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Уведомление с ID=" + notification.getId() + " не найдено для обновления");
            }
            log.info("AbstractNotificationDao.updateNotification: уведомление обновлено");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractNotificationDao.updateNotification: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления уведомления", e);
        }
    }


    public void deleteNotification(Integer id) throws AppException {
        try {
            log.debug("AbstractNotificationDao.deleteNotification: удаление уведомления ID=" + id);
            boolean removed = notifications.removeIf(n -> n.getId().equals(id));
            if (!removed) {
                throw new AppException("Уведомление с ID=" + id + " не найдено для удаления");
            }
            log.info("AbstractNotificationDao.deleteNotification: уведомление удалено");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractNotificationDao.deleteNotification: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления уведомления", e);
        }
    }
}