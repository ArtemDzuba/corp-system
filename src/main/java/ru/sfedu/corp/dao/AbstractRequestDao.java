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
    private long nextId = 1;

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

    public Request getRequestById(long id) throws AppException {
        log.debug("AbstractRequestDao.getRequestById: поиск по ID=" + id);
        for (Request r : requests) {
            if (r.getId() != null && r.getId().equals(id)) {
                return r;
            }
        }
        throw new AppException("Запрос с ID=" + id + " не найден");
    }

    public List<Request> getAllRequests() throws AppException {
        log.debug("AbstractRequestDao.getAllRequests: получение всех запросов");
        return new ArrayList<>(requests);
    }

    public List<Request> findRequestsByType(RequestType type) throws AppException {
        log.debug("AbstractRequestDao.findRequestsByType: поиск запросов типа " + type);
        List<Request> result = new ArrayList<>();
        for (Request r : requests) {
            if (r.getType() == type) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Request> findRequestsByAuthor(long authorId) throws AppException {
        log.debug("AbstractRequestDao.findRequestsByAuthor: поиск заявок автора ID=" + authorId);
        List<Request> result = new ArrayList<>();
        for (Request r : requests) {
            if (r.getAuthorId() != null && r.getAuthorId().equals(authorId)) {
                result.add(r);
            }
        }
        return result;
    }

    public void updateRequest(Request req) throws AppException {
        log.debug("AbstractRequestDao.updateRequest: обновление запроса ID=" + req.getId());
        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i).getId() != null && requests.get(i).getId().equals(req.getId())) {
                requests.set(i, req);
                log.info("AbstractRequestDao.updateRequest: запрос обновлен");
                return;
            }
        }
        throw new AppException("Запрос с ID=" + req.getId() + " не найден для обновления");
    }

    public void deleteRequest(long id) throws AppException {
        log.debug("AbstractRequestDao.deleteRequest: удаление запроса ID=" + id);
        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i).getId() != null && requests.get(i).getId().equals(id)) {
                requests.remove(i);
                log.info("AbstractRequestDao.deleteRequest: запрос удален");
                return;
            }
        }
        throw new AppException("Запрос с ID=" + id + " не найден для удаления");
    }

    private DataProvider<Request> dataProvider;

    public void setDataProvider(DataProvider<Request> provider) {
        this.dataProvider = provider;
        log.info("AbstractRequestDao: установлен провайдер данных " + (provider != null ? provider.getClass().getSimpleName() : "null"));
    }

    public void saveToStorage() throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен для сохранения");
        }
        dataProvider.saveAll(this.requests);
        log.info("AbstractRequestDao: все заявки сохранены в хранилище");
    }

    public void loadFromStorage() throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен для загрузки");
        }
        List<Request> loadedReqs = dataProvider.loadAll();
        this.requests.clear();
        this.requests.addAll(loadedReqs);

        if (!this.requests.isEmpty()) {
            long maxId = 0;
            for (Request r : this.requests) {
                if (r.getId() != null && r.getId() > maxId) {
                    maxId = r.getId();
                }
            }
            this.nextId = maxId + 1;
        }
        log.info("AbstractRequestDao: загружено " + loadedReqs.size() + " заявок из хранилища");
    }

    public Request loadFromStorageById(long id) throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        return dataProvider.loadById(id);
    }

    public void updateInStorage(Request req) throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        dataProvider.update(req);
    }

    public void deleteFromStorage(long id) throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        dataProvider.deleteById(id);
    }
}