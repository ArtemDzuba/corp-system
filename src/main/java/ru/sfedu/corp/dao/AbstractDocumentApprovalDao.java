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
    private int nextId = 1;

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

    public DocumentApproval getDocumentApprovalById(Integer id) throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.getDocumentApprovalById: поиск по ID=" + id);
            return approvals.stream()
                    .filter(a -> a.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Этап с ID=" + id + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.getDocumentApprovalById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска этапа", e);
        }
    }

    public List<DocumentApproval> getAllDocumentApprovals() throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.getAllDocumentApprovals: получение всех этапов");
            return new ArrayList<>(approvals);
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.getAllDocumentApprovals: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка этапов", e);
        }
    }

    public List<DocumentApproval> findApprovalsByStatus(ApprovalStatus status) throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.findApprovalsByStatus: поиск этапов со статусом " + status);
            return approvals.stream()
                    .filter(a -> a.getStatus() == status)
                    .toList();
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.findApprovalsByStatus: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска этапов по статусу", e);
        }
    }

    public List<DocumentApproval> findApprovalsByDocument(Integer documentId) throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.findApprovalsByDocument: поиск этапов документа ID=" + documentId);
            return approvals.stream()
                    .filter(a -> a.getDocumentId() != null && a.getDocumentId().equals(documentId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.findApprovalsByDocument: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска этапов по документу", e);
        }
    }

    public List<DocumentApproval> findApprovalsByApprover(Integer approverId) throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.findApprovalsByApprover: поиск этапов согласующего ID=" + approverId);
            return approvals.stream()
                    .filter(a -> a.getApproverId() != null && a.getApproverId().equals(approverId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.findApprovalsByApprover: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска этапов по согласующему", e);
        }
    }

    public void updateDocumentApproval(DocumentApproval approval) throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.updateDocumentApproval: обновление этапа ID=" + approval.getId());
            boolean updated = false;
            for (int i = 0; i < approvals.size(); i++) {
                if (approvals.get(i).getId().equals(approval.getId())) {
                    approvals.set(i, approval);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Этап с ID=" + approval.getId() + " не найден для обновления");
            }
            log.info("AbstractDocumentApprovalDao.updateDocumentApproval: этап обновлен");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.updateDocumentApproval: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления этапа", e);
        }
    }

    public void deleteDocumentApproval(Integer id) throws AppException {
        try {
            log.debug("AbstractDocumentApprovalDao.deleteDocumentApproval: удаление этапа ID=" + id);
            boolean removed = approvals.removeIf(a -> a.getId().equals(id));
            if (!removed) {
                throw new AppException("Этап с ID=" + id + " не найден для удаления");
            }
            log.info("AbstractDocumentApprovalDao.deleteDocumentApproval: этап удален");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDocumentApprovalDao.deleteDocumentApproval: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления этапа", e);
        }
    }
}