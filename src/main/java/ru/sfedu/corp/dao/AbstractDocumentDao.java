package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentStatus;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDocumentDao {
    private static final Logger log = LogManager.getLogger(AbstractDocumentDao.class);
    protected List<Document> documents = new ArrayList<>();

    public void addDocument(Document doc) {
        try {
            log.debug("AbstractDocumentDao.addDocument: добавление документа " + doc.getTitle());
            documents.add(doc);
            log.info("AbstractDocumentDao.addDocument: документ добавлен");
        } catch (Exception e) {
            log.error("AbstractDocumentDao.addDocument: ошибка - " + e.getMessage());
        }
    }

    public List<Document> findDocumentsByStatus(DocumentStatus status) {
        try {
            log.debug("AbstractDocumentDao.findDocumentsByStatus: поиск по статусу " + status);
            return documents.stream().filter(d -> d.getStatus() == status).toList();
        } catch (Exception e) {
            log.error("AbstractDocumentDao.findDocumentsByStatus: ошибка - " + e.getMessage());
            return new ArrayList<>();
        }
    }
}