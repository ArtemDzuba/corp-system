package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.DocumentApproval;
import ru.sfedu.corp.beans.ApprovalStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDocumentApprovalDao {
    private static final Logger log = LogManager.getLogger(AbstractDocumentApprovalDao.class);
    protected List<DocumentApproval> approvals = new ArrayList<>();
    private long nextId = 1;

    public void addDocumentApproval(DocumentApproval approval) throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.addDocumentApproval: добавление этапа согласования");
            if (approval.getId() == null) {
                approval.setId(nextId++);
            }
            approvals.add(approval);
            log.info("AbstractDocumentApprovalDao.addDocumentApproval: этап добавлен с ID=" + approval.getId());
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.addDocumentApproval: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить этап согласования", e);
        }
    }

    public DocumentApproval getDocumentApprovalById(long id) throws AppException {
        log.debug("AbstractDocumentApprovalDao.getDocumentApprovalById: поиск по ID=" + id);
        for (DocumentApproval a : approvals) {
            if (a.getId() != null && a.getId().equals(id)) {
                return a;
            }
        }
        throw new AppException("Этап с ID=" + id + " не найден");
    }

    public List<DocumentApproval> getAllDocumentApprovals() throws AppException {
        log.debug("AbstractDocumentApprovalDao.getAllDocumentApprovals: получение всех этапов");
        return new ArrayList<>(approvals);
    }

    public List<DocumentApproval> findApprovalsByStatus(ApprovalStatus status) throws AppException {
        log.debug("AbstractDocumentApprovalDao.findApprovalsByStatus: поиск этапов со статусом " + status);
        List<DocumentApproval> result = new ArrayList<>();
        for (DocumentApproval a : approvals) {
            if (a.getStatus() == status) {
                result.add(a);
            }
        }
        return result;
    }

    public List<DocumentApproval> findApprovalsByDocument(long documentId) throws AppException {
        log.debug("AbstractDocumentApprovalDao.findApprovalsByDocument: поиск этапов документа ID=" + documentId);
        List<DocumentApproval> result = new ArrayList<>();
        for (DocumentApproval a : approvals) {
            if (a.getDocumentId() != null && a.getDocumentId().equals(documentId)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<DocumentApproval> findApprovalsByApprover(long approverId) throws AppException {
        log.debug("AbstractDocumentApprovalDao.findApprovalsByApprover: поиск этапов согласующего ID=" + approverId);
        List<DocumentApproval> result = new ArrayList<>();
        for (DocumentApproval a : approvals) {
            if (a.getApproverId() != null && a.getApproverId().equals(approverId)) {
                result.add(a);
            }
        }
        return result;
    }

    public void updateDocumentApproval(DocumentApproval approval) throws AppException {
        log.debug("AbstractDocumentApprovalDao.updateDocumentApproval: обновление этапа ID=" + approval.getId());
        for (int i = 0; i < approvals.size(); i++) {
            if (approvals.get(i).getId() != null && approvals.get(i).getId().equals(approval.getId())) {
                approvals.set(i, approval);
                log.info("AbstractDocumentApprovalDao.updateDocumentApproval: этап обновлен");
                return;
            }
        }
        throw new AppException("Этап с ID=" + approval.getId() + " не найден для обновления");
    }

    public void deleteDocumentApproval(long id) throws AppException {
        log.debug("AbstractDocumentApprovalDao.deleteDocumentApproval: удаление этапа ID=" + id);
        for (int i = 0; i < approvals.size(); i++) {
            if (approvals.get(i).getId() != null && approvals.get(i).getId().equals(id)) {
                approvals.remove(i);
                log.info("AbstractDocumentApprovalDao.deleteDocumentApproval: этап удален");
                return;
            }
        }
        throw new AppException("Этап с ID=" + id + " не найден для удаления");
    }

    private DataProvider<DocumentApproval> dataProvider;
    public void setDataProvider(DataProvider<DocumentApproval> provider) { this.dataProvider = provider; }
    public void saveToStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.saveAll(this.approvals);
    }
    public void loadFromStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        List<DocumentApproval> loaded = dataProvider.loadAll();
        this.approvals.clear(); this.approvals.addAll(loaded);
        if (!this.approvals.isEmpty()) {
            long maxId = 0;
            for (DocumentApproval a : this.approvals) { if (a.getId() != null && a.getId() > maxId) maxId = a.getId(); }
            this.nextId = maxId + 1;
        }
    }
    public DocumentApproval loadFromStorageById(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        return dataProvider.loadById(id);
    }
    public void updateInStorage(DocumentApproval entity) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.update(entity);
    }
    public void deleteFromStorage(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.deleteById(id);
    }
}