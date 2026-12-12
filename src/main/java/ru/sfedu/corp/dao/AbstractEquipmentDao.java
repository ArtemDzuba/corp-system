package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Equipment;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractEquipmentDao {
    private static final Logger log = LogManager.getLogger(AbstractEquipmentDao.class);
    protected List<Equipment> equipmentList = new ArrayList<>();
    private int nextId = 1;

    public void addEquipment(Equipment eq) throws AppException {
        try {
            log.debug("AbstractEquipmentDao.addEquipment: добавление оборудования " + eq.getInventoryNumber());
            if (eq.getId() == null) {
                eq.setId(nextId++);
            }
            equipmentList.add(eq);
            log.info("AbstractEquipmentDao.addEquipment: оборудование добавлено с ID=" + eq.getId());
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.addEquipment: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить оборудование", e);
        }
    }

    public Equipment getEquipmentById(Integer id) throws AppException {
        try {
            log.debug("AbstractEquipmentDao.getEquipmentById: поиск по ID=" + id);
            return equipmentList.stream()
                    .filter(e -> e.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Оборудование с ID=" + id + " не найдено"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.getEquipmentById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска оборудования", e);
        }
    }

    public List<Equipment> getAllEquipment() throws AppException {
        try {
            log.debug("AbstractEquipmentDao.getAllEquipment: получение всего оборудования");
            return new ArrayList<>(equipmentList);
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.getAllEquipment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка оборудования", e);
        }
    }

    public Equipment findEquipmentByInventoryNumber(String number) throws AppException {
        try {
            log.debug("AbstractEquipmentDao.findEquipmentByInventoryNumber: поиск по инв. номеру " + number);
            return equipmentList.stream()
                    .filter(e -> e.getInventoryNumber().equals(number))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Оборудование с инв. номером '" + number + "' не найдено"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.findEquipmentByInventoryNumber: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска оборудования", e);
        }
    }

    public List<Equipment> findEquipmentByAssignee(Integer assignedToId) throws AppException {
        try {
            log.debug("AbstractEquipmentDao.findEquipmentByAssignee: поиск оборудования пользователя ID=" + assignedToId);
            return equipmentList.stream()
                    .filter(e -> e.getAssignedToId() != null && e.getAssignedToId().equals(assignedToId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.findEquipmentByAssignee: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска оборудования по пользователю", e);
        }
    }

    public void updateEquipment(Equipment eq) throws AppException {
        try {
            log.debug("AbstractEquipmentDao.updateEquipment: обновление оборудования ID=" + eq.getId());
            boolean updated = false;
            for (int i = 0; i < equipmentList.size(); i++) {
                if (equipmentList.get(i).getId().equals(eq.getId())) {
                    equipmentList.set(i, eq);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Оборудование с ID=" + eq.getId() + " не найдено для обновления");
            }
            log.info("AbstractEquipmentDao.updateEquipment: оборудование обновлено");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.updateEquipment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления оборудования", e);
        }
    }

    public void deleteEquipment(Integer id) throws AppException {
        try {
            log.debug("AbstractEquipmentDao.deleteEquipment: удаление оборудования ID=" + id);
            boolean removed = equipmentList.removeIf(e -> e.getId().equals(id));
            if (!removed) {
                throw new AppException("Оборудование с ID=" + id + " не найдено для удаления");
            }
            log.info("AbstractEquipmentDao.deleteEquipment: оборудование удалено");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.deleteEquipment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления оборудования", e);
        }
    }
}