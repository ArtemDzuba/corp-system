package ru.sfedu.corp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.HistoryContent;
import ru.sfedu.corp.beans.HistoryStatus;
import ru.sfedu.corp.beans.Request;
import ru.sfedu.corp.dao.AbstractRequestDao;
import ru.sfedu.corp.dao.HistoryRepository;
import ru.sfedu.corp.exception.AppException;
import ru.sfedu.corp.util.JsonConverter;

public class RequestService {
    private static final Logger log = LogManager.getLogger(RequestService.class);

    private final AbstractRequestDao requestDao;
    private final HistoryRepository historyRepo;

    public RequestService(AbstractRequestDao requestDao, HistoryRepository historyRepo) {
        this.requestDao = requestDao;
        this.historyRepo = historyRepo;
    }

    public void submitRequest(Request req, Integer authorId) throws AppException {
        if (req == null || req.getTitle() == null || req.getTitle().trim().isEmpty()) {
            throw new AppException("Название заявки не может быть пустым");
        }

        req.setAuthorId(authorId);
        requestDao.addRequest(req);

        saveHistory("Request", "submitRequest", req, HistoryStatus.SUCCESS);
        log.info("RequestService: Заявка подана и записана в историю");
    }

    private void saveHistory(String className, String methodName, Object obj, HistoryStatus status) {
        try {
            String json = JsonConverter.objectToJson(obj);
            HistoryContent history = new HistoryContent(className, "actor_" + "system", methodName, json, status);
            historyRepo.saveHistory(history);
        } catch (Exception e) {
            log.error("Ошибка сохранения истории: " + e.getMessage());
        }
    }
}