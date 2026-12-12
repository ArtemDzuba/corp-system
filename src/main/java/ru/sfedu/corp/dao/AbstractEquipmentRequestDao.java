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
        try {
            log.debug("AbstractEquipmentRequestDao.getEquipmentRequestById: поиск по ID=" + id);
            return requests.stream()
                    .filter(r -> r.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Заявка с ID=" + id + " не найдена"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.getEquipmentRequestById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска заявки", e);
        }
    }

    public List<EquipmentRequest> getAllEquipmentRequests() throws AppException {
        try {
            log.debug("AbstractEquipmentRequestDao.getAllEquipmentRequests: получение всех заявок");
            return new ArrayList<>(requests);
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.getAllEquipmentRequests: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка заявок", e);
        }
    }

    public List<EquipmentRequest> findEquipmentRequestsByStatus(EquipmentRequestStatus status) throws AppException {
        try {
            log.debug("AbstractEquipmentRequestDao.findEquipmentRequestsByStatus: поиск заявок со статусом " + status);
            return requests.stream()
                    .filter(r -> r.getStatus() == status)
                    .toList();
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.findEquipmentRequestsByStatus: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска заявок по статусу", e);
        }
    }

    public List<EquipmentRequest> findRequestsByEquipment(Integer equipmentId) throws AppException {
        try {
            log.debug("AbstractEquipmentRequestDao.findRequestsByEquipment: поиск заявок оборудования ID=" + equipmentId);
            return requests.stream()
                    .filter(r -> r.getEquipmentId() != null && r.getEquipmentId().equals(equipmentId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.findRequestsByEquipment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска заявок по оборудованию", e);
        }
    }

    public List<EquipmentRequest> findRequestsByAuthor(Integer authorId) throws AppException {
        try {
            log.debug("AbstractEquipmentRequestDao.findRequestsByAuthor: поиск заявок автора ID=" + authorId);
            return requests.stream()
                    .filter(r -> r.getAuthorId() != null && r.getAuthorId().equals(authorId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.findRequestsByAuthor: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска заявок по автору", e);
        }
    }

    public void updateEquipmentRequest(EquipmentRequest request) throws AppException {
        try {
            log.debug("AbstractEquipmentRequestDao.updateEquipmentRequest: обновление заявки ID=" + request.getId());
            boolean updated = false;
            for (int i = 0; i < requests.size(); i++) {
                if (requests.get(i).getId().equals(request.getId())) {
                    requests.set(i, request);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Заявка с ID=" + request.getId() + " не найдена для обновления");
            }
            log.info("AbstractEquipmentRequestDao.updateEquipmentRequest: заявка обновлена");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.updateEquipmentRequest: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления заявки", e);
        }
    }

    public void deleteEquipmentRequest(Integer id) throws AppException {
        try {
            log.debug("AbstractEquipmentRequestDao.deleteEquipmentRequest: удаление заявки ID=" + id);
            boolean removed = requests.removeIf(r -> r.getId().equals(id));
            if (!removed) {
                throw new AppException("Заявка с ID=" + id + " не найдена для удаления");
            }
            log.info("AbstractEquipmentRequestDao.deleteEquipmentRequest: заявка удалена");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractEquipmentRequestDao.deleteEquipmentRequest: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления заявки", e);
        }
    }
}