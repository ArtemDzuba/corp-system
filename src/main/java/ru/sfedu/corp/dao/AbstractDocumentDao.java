package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentApproval;
import ru.sfedu.corp.beans.DocumentStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDocumentDao {
    private static final Logger log = LogManager.getLogger(AbstractDocumentDao.class);
    protected List<Document> documents = new ArrayList<>();
    private AbstractDocumentApprovalDao approvalDao;

    public void setApprovalDao(AbstractDocumentApprovalDao approvalDao) {
        this.approvalDao = approvalDao;
    }

    public AbstractDocumentApprovalDao getApprovalDao() {
        return this.approvalDao;
    }
    private long nextId = 1;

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

    public Document getDocumentById(long id) throws AppException {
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

    public List<Document> findDocumentsByOwner(long ownerId) throws AppException {
        log.debug("AbstractDocumentDao.findDocumentsByOwner: поиск документов владельца ID=" + ownerId);
        List<Document> result = new ArrayList<>();
        for (Document d : documents) {
            if (d.getOwnerId() != null && d.getOwnerId().equals(ownerId)) {
                result.add(d);
            }
        }
        return result;
    }

    public List<Document> findDocumentsByCreator(long createdById) throws AppException {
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

    public void deleteDocument(long id) throws AppException {
        log.debug("AbstractDocumentDao.deleteDocument: удаление документа ID=" + id + " и каскадное удаление этапов согласования");

        // 1. Находим документ
        Document documentToDelete = null;
        for (Document d : documents) {
            if (d.getId() != null && d.getId().equals(id)) {
                documentToDelete = d;
                break;
            }
        }

        if (documentToDelete == null) {
            throw new AppException("Документ с ID=" + id + " не найден для удаления");
        }

        if (approvalDao != null) {
            List<DocumentApproval> allApprovals = approvalDao.getAllDocumentApprovals();
            List<Long> approvalsToDelete = new ArrayList<>();
            for (DocumentApproval a : allApprovals) {
                if (a.getDocumentId() != null && a.getDocumentId().equals(id)) {
                    approvalsToDelete.add(a.getId());
                }
            }

            for (long approvalId : approvalsToDelete) {
                approvalDao.deleteDocumentApproval(approvalId);
            }
            log.info("AbstractDocumentDao.deleteDocument: удалено " + approvalsToDelete.size() + " этапов согласования");
        }

        documents.remove(documentToDelete);
        log.info("AbstractDocumentDao.deleteDocument: документ ID=" + id + " успешно удален");
    }

    private DataProvider<Document> dataProvider;

    public void setDataProvider(DataProvider<Document> provider) {
        this.dataProvider = provider;
        log.info("AbstractDocumentDao: установлен провайдер данных");
    }

    public void saveToStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер данных не установлен");
        dataProvider.saveAll(this.documents);
        log.info("AbstractDocumentDao: документы сохранены в хранилище");
    }

    public void loadFromStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер данных не установлен");
        List<Document> loaded = dataProvider.loadAll();
        this.documents.clear();
        this.documents.addAll(loaded);

        if (!this.documents.isEmpty()) {
            long maxId = 0;
            for (Document d : this.documents) {
                if (d.getId() != null && d.getId() > maxId) maxId = d.getId();
            }
            this.nextId = maxId + 1;
        }
        log.info("AbstractDocumentDao: загружено " + loaded.size() + " документов");
    }

    public Document loadFromStorageById(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер данных не установлен");
        return dataProvider.loadById(id);
    }
}