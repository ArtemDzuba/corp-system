package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.EquipmentRequest;
import ru.sfedu.corp.beans.EquipmentRequestStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractEquipmentRequestDao {
    private static final Logger log = LogManager.getLogger(AbstractEquipmentRequestDao.class);
    protected List<EquipmentRequest> requests = new ArrayList<>();
    private int nextId = 1;

    public void addEquipmentRequest(EquipmentRequest request) throws AppException {
        try {
            log.debug("AbstractEquipmentRequestDao.addEquipmentRequest: добавление заявки на оборудование");
            if (request.getId() == null) {
                request.setId(nextId++);
            }
            requests.add(request);
            log.info("AbstractEquipmentRequestDao.addEquipmentRequest: заявка добавлена с ID=" + request.getId());
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.addEquipmentRequest: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить заявку на оборудование", e);
        }
    }

    public EquipmentRequest getEquipmentRequestById(Integer id) throws AppException {
        log.debug("AbstractEquipmentRequestDao.getEquipmentRequestById: поиск по ID=" + id);
        for (EquipmentRequest r : requests) {
            if (r.getId() != null && r.getId().equals(id)) {
                return r;
            }
        }
        throw new AppException("Заявка с ID=" + id + " не найдена");
    }

    public List<EquipmentRequest> getAllEquipmentRequests() throws AppException {
        log.debug("AbstractEquipmentRequestDao.getAllEquipmentRequests: получение всех заявок");
        return new ArrayList<>(requests);
    }

    public List<EquipmentRequest> findEquipmentRequestsByStatus(EquipmentRequestStatus status) throws AppException {
        log.debug("AbstractEquipmentRequestDao.findEquipmentRequestsByStatus: поиск заявок со статусом " + status);
        List<EquipmentRequest> result = new ArrayList<>();
        for (EquipmentRequest r : requests) {
            if (r.getStatus() == status) {
                result.add(r);
            }
        }
        return result;
    }

    public List<EquipmentRequest> findRequestsByEquipment(Integer equipmentId) throws AppException {
        log.debug("AbstractEquipmentRequestDao.findRequestsByEquipment: поиск заявок оборудования ID=" + equipmentId);
        List<EquipmentRequest> result = new ArrayList<>();
        for (EquipmentRequest r : requests) {
            if (r.getEquipmentId() != null && r.getEquipmentId().equals(equipmentId)) {
                result.add(r);
            }
        }
        return result;
    }

    public List<EquipmentRequest> findRequestsByAuthor(Integer authorId) throws AppException {
        log.debug("AbstractEquipmentRequestDao.findRequestsByAuthor: поиск заявок автора ID=" + authorId);
        List<EquipmentRequest> result = new ArrayList<>();
        for (EquipmentRequest r : requests) {
            if (r.getAuthorId() != null && r.getAuthorId().equals(authorId)) {
                result.add(r);
            }
        }
        return result;
    }

    public void updateEquipmentRequest(EquipmentRequest request) throws AppException {
        log.debug("AbstractEquipmentRequestDao.updateEquipmentRequest: обновление заявки ID=" + request.getId());
        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i).getId() != null && requests.get(i).getId().equals(request.getId())) {
                requests.set(i, request);
                log.info("AbstractEquipmentRequestDao.updateEquipmentRequest: заявка обновлена");
                return;
            }
        }
        throw new AppException("Заявка с ID=" + request.getId() + " не найдена для обновления");
    }

    public void deleteEquipmentRequest(Integer id) throws AppException {
        log.debug("AbstractEquipmentRequestDao.deleteEquipmentRequest: удаление заявки ID=" + id);
        for (int i = 0; i < requests.size(); i++) {
            if (requests.get(i).getId() != null && requests.get(i).getId().equals(id)) {
                requests.remove(i);
                log.info("AbstractEquipmentRequestDao.deleteEquipmentRequest: заявка удалена");
                return;
            }
        }
        throw new AppException("Заявка с ID=" + id + " не найдена для удаления");
    }
}