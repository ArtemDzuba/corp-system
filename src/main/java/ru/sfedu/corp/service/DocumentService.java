package ru.sfedu.corp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.HistoryContent;
import ru.sfedu.corp.beans.HistoryStatus;
import ru.sfedu.corp.dao.AbstractDocumentDao;
import ru.sfedu.corp.dao.HistoryRepository;
import ru.sfedu.corp.exception.AppException;
import ru.sfedu.corp.util.JsonConverter;

public class DocumentService {
    private static final Logger log = LogManager.getLogger(DocumentService.class);

    private final AbstractDocumentDao documentDao;
    private final HistoryRepository historyRepo;

    public DocumentService(AbstractDocumentDao documentDao, HistoryRepository historyRepo) {
        this.documentDao = documentDao;
        this.historyRepo = historyRepo;
    }

    public void createDocument(Document doc, Integer createdById) throws AppException {
        if (doc == null || doc.getTitle() == null || doc.getTitle().trim().isEmpty()) {
            throw new AppException("Название документа не может быть пустым");
        }

        doc.setCreatedById(createdById);
        documentDao.addDocument(doc);

        saveHistory("Document", "createDocument", doc, HistoryStatus.SUCCESS, createdById);
        log.info("DocumentService: Документ создан и записан в историю");
    }

    public void updateDocumentStatus(Document doc, Integer actorId) throws AppException {
        if (doc == null || doc.getId() == null) {
            throw new AppException("Документ и его ID не могут быть null");
        }

        documentDao.updateDocument(doc);

        saveHistory("Document", "updateDocumentStatus", doc, HistoryStatus.SUCCESS, actorId);
        log.info("DocumentService: Статус документа обновлен и записан в историю");
    }

    private void saveHistory(String className, String methodName, Object obj, HistoryStatus status, Integer actorId) {
        try {
            String json = JsonConverter.objectToJson(obj);
            String actor = actorId != null ? "user_" + actorId : "system";
            HistoryContent history = new HistoryContent(className, actor, methodName, json, status);
            historyRepo.saveHistory(history);
        } catch (Exception e) {
            log.error("Ошибка сохранения истории: " + e.getMessage());
        }
    }
}