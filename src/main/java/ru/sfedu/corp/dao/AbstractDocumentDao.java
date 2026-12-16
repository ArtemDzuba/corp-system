package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDocumentDao {
    private static final Logger log = LogManager.getLogger(AbstractDocumentDao.class);
    protected List<Document> documents = new ArrayList<>();
    private int nextId = 1;

    public void addDocument(Document doc) throws AppException {
        try {
            log.debug("AbstractDocumentDao.addDocument: добавление документа " + doc.getTitle());
            if (doc.getId() == null) {
                doc.setId(nextId++);
            }
            documents.add(doc);
            log.info("AbstractDocumentDao.addDocument: документ добавлен с ID=" + doc.getId());
        } catch (Exception e) {
            log.error("AbstractDocumentDao.addDocument: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить документ", e);
        }
    }

    public Document getDocumentById(Integer id) throws AppException {
        log.debug("AbstractDocumentDao.getDocumentById: поиск по ID=" + id);
        for (Document d : documents) {
            if (d.getId() != null && d.getId().equals(id)) {
                return d;
            }
        }
        throw new AppException("Документ с ID=" + id + " не найден");
    }

    public List<Document> getAllDocuments() throws AppException {
        log.debug("AbstractDocumentDao.getAllDocuments: получение всех документов");
        return new ArrayList<>(documents);
    }

    public List<Document> findDocumentsByStatus(DocumentStatus status) throws AppException {
        log.debug("AbstractDocumentDao.findDocumentsByStatus: поиск по статусу " + status);
        List<Document> result = new ArrayList<>();
        for (Document d : documents) {
            if (d.getStatus() == status) {
                result.add(d);
            }
        }
        return result;
    }

    public List<Document> findDocumentsByOwner(Integer ownerId) throws AppException {
        log.debug("AbstractDocumentDao.findDocumentsByOwner: поиск документов владельца ID=" + ownerId);
        List<Document> result = new ArrayList<>();
        for (Document d : documents) {
            if (d.getOwnerId() != null && d.getOwnerId().equals(ownerId)) {
                result.add(d);
            }
        }
        return result;
    }

    public List<Document> findDocumentsByCreator(Integer createdById) throws AppException {
        log.debug("AbstractDocumentDao.findDocumentsByCreator: поиск документов создателя ID=" + createdById);
        List<Document> result = new ArrayList<>();
        for (Document d : documents) {
            if (d.getCreatedById() != null && d.getCreatedById().equals(createdById)) {
                result.add(d);
            }
        }
        return result;
    }

    public void updateDocument(Document doc) throws AppException {
        log.debug("AbstractDocumentDao.updateDocument: обновление документа ID=" + doc.getId());
        for (int i = 0; i < documents.size(); i++) {
            if (documents.get(i).getId() != null && documents.get(i).getId().equals(doc.getId())) {
                documents.set(i, doc);
                log.info("AbstractDocumentDao.updateDocument: документ обновлен");
                return;
            }
        }
        throw new AppException("Документ с ID=" + doc.getId() + " не найден для обновления");
    }

    public void deleteDocument(Integer id) throws AppException {
        log.debug("AbstractDocumentDao.deleteDocument: удаление документа ID=" + id);
        for (int i = 0; i < documents.size(); i++) {
            if (documents.get(i).getId() != null && documents.get(i).getId().equals(id)) {
                documents.remove(i);
                log.info("AbstractDocumentDao.deleteDocument: документ удален");
                return;
            }
        }
        throw new AppException("Документ с ID=" + id + " не найден для удаления");
    }
}