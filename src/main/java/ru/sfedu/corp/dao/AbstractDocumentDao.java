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
        try {
            log.debug("AbstractDocumentDao.getDocumentById: поиск по ID=" + id);
            return documents.stream()
                    .filter(d -> d.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Документ с ID=" + id + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDocumentDao.getDocumentById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска документа", e);
        }
    }

    public List<Document> getAllDocuments() throws AppException {
        try {
            log.debug("AbstractDocumentDao.getAllDocuments: получение всех документов");
            return new ArrayList<>(documents);
        } catch (Exception e) {
            log.error("AbstractDocumentDao.getAllDocuments: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка документов", e);
        }
    }

    public List<Document> findDocumentsByStatus(DocumentStatus status) throws AppException {
        try {
            log.debug("AbstractDocumentDao.findDocumentsByStatus: поиск по статусу " + status);
            return documents.stream()
                    .filter(d -> d.getStatus() == status)
                    .toList();
        } catch (Exception e) {
            log.error("AbstractDocumentDao.findDocumentsByStatus: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска документов по статусу", e);
        }
    }

    public List<Document> findDocumentsByOwner(Integer ownerId) throws AppException {
        try {
            log.debug("AbstractDocumentDao.findDocumentsByOwner: поиск документов владельца ID=" + ownerId);
            return documents.stream()
                    .filter(d -> d.getOwnerId() != null && d.getOwnerId().equals(ownerId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractDocumentDao.findDocumentsByOwner: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска документов по владельцу", e);
        }
    }

    public List<Document> findDocumentsByCreator(Integer createdById) throws AppException {
        try {
            log.debug("AbstractDocumentDao.findDocumentsByCreator: поиск документов создателя ID=" + createdById);
            return documents.stream()
                    .filter(d -> d.getCreatedById() != null && d.getCreatedById().equals(createdById))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractDocumentDao.findDocumentsByCreator: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска документов по создателю", e);
        }
    }

    public void updateDocument(Document doc) throws AppException {
        try {
            log.debug("AbstractDocumentDao.updateDocument: обновление документа ID=" + doc.getId());
            boolean updated = false;
            for (int i = 0; i < documents.size(); i++) {
                if (documents.get(i).getId().equals(doc.getId())) {
                    documents.set(i, doc);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Документ с ID=" + doc.getId() + " не найден для обновления");
            }
            log.info("AbstractDocumentDao.updateDocument: документ обновлен");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDocumentDao.updateDocument: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления документа", e);
        }
    }

    public void deleteDocument(Integer id) throws AppException {
        try {
            log.debug("AbstractDocumentDao.deleteDocument: удаление документа ID=" + id);
            boolean removed = documents.removeIf(d -> d.getId().equals(id));
            if (!removed) {
                throw new AppException("Документ с ID=" + id + " не найден для удаления");
            }
            log.info("AbstractDocumentDao.deleteDocument: документ удален");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDocumentDao.deleteDocument: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления документа", e);
        }
    }

}