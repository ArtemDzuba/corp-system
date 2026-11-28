package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Request;
import ru.sfedu.corp.beans.RequestType;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractRequestDao {
    private static final Logger log = LogManager.getLogger(AbstractRequestDao.class);
    protected List<Request> requests = new ArrayList<>();

    public void addRequest(Request req) {
        try {
            log.debug("AbstractRequestDao.addRequest: создание запроса типа " + req.getType());
            requests.add(req);
            log.info("AbstractRequestDao.addRequest: запрос создан");
        } catch (Exception e) {
            log.error("AbstractRequestDao.addRequest: ошибка - " + e.getMessage());
        }
    }

    public List<Request> findRequestsByType(RequestType type) {
        try {
            log.debug("AbstractRequestDao.findRequestsByType: поиск запросов типа " + type);
            return requests.stream().filter(r -> r.getType() == type).toList();
        } catch (Exception e) {
            log.error("AbstractRequestDao.findRequestsByType: ошибка - " + e.getMessage());
            return new ArrayList<>();
        }
    }
}