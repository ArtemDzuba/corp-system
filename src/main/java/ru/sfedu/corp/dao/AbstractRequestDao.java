package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Request;
import ru.sfedu.corp.beans.RequestType;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractRequestDao {
    private static final Logger log = LogManager.getLogger(AbstractRequestDao.class);
    protected List<Request> requests = new ArrayList<>();
    private int nextId = 1;


    public void addRequest(Request req) throws AppException {
        try {
            log.debug("AbstractRequestDao.addRequest: создание запроса типа " + req.getType());
            if (req.getId() == null) {
                req.setId(nextId++);
            }
            requests.add(req);
            log.info("AbstractRequestDao.addRequest: запрос создан с ID=" + req.getId());
        } catch (Exception e) {
            log.error("AbstractRequestDao.addRequest: ошибка - " + e.getMessage());
            throw new AppException("Не удалось создать запрос", e);
        }
    }

    public Request getRequestById(Integer id) throws AppException {
        try {
            log.debug("AbstractRequestDao.getRequestById: поиск по ID=" + id);
            return requests.stream()
                    .filter(r -> r.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Запрос с ID=" + id + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractRequestDao.getRequestById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска запроса", e);
        }
    }

    public List<Request> getAllRequests() throws AppException {
        try {
            log.debug("AbstractRequestDao.getAllRequests: получение всех запросов");
            return new ArrayList<>(requests);
        } catch (Exception e) {
            log.error("AbstractRequestDao.getAllRequests: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка запросов", e);
        }
    }

    public List<Request> findRequestsByType(RequestType type) throws AppException {
        try {
            log.debug("AbstractRequestDao.findRequestsByType: поиск запросов типа " + type);
            return requests.stream()
                    .filter(r -> r.getType() == type)
                    .toList();
        } catch (Exception e) {
            log.error("AbstractRequestDao.findRequestsByType: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска запросов по типу", e);
        }
    }

    public void updateRequest(Request req) throws AppException {
        try {
            log.debug("AbstractRequestDao.updateRequest: обновление запроса ID=" + req.getId());
            boolean updated = false;
            for (int i = 0; i < requests.size(); i++) {
                if (requests.get(i).getId().equals(req.getId())) {
                    requests.set(i, req);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Запрос с ID=" + req.getId() + " не найден для обновления");
            }
            log.info("AbstractRequestDao.updateRequest: запрос обновлен");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractRequestDao.updateRequest: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления запроса", e);
        }
    }

    public List<Request> findRequestsByAuthor(Integer authorId) throws AppException {
        try {
            log.debug("AbstractRequestDao.findRequestsByAuthor: поиск заявок автора ID=" + authorId);
            return requests.stream()
                    .filter(r -> r.getAuthorId() != null && r.getAuthorId().equals(authorId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractRequestDao.findRequestsByAuthor: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска заявок по автору", e);
        }
    }

    public void deleteRequest(Integer id) throws AppException {
        try {
            log.debug("AbstractRequestDao.deleteRequest: удаление запроса ID=" + id);
            boolean removed = requests.removeIf(r -> r.getId().equals(id));
            if (!removed) {
                throw new AppException("Запрос с ID=" + id + " не найден для удаления");
            }
            log.info("AbstractRequestDao.deleteRequest: запрос удален");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractRequestDao.deleteRequest: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления запроса", e);
        }
    }
}