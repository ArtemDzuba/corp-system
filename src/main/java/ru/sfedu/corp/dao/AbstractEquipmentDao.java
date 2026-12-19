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
    private long nextId = 1;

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

    public Equipment getEquipmentById(long id) throws AppException {
        log.debug("AbstractEquipmentDao.getEquipmentById: поиск по ID=" + id);
        for (Equipment e : equipmentList) {
            if (e.getId() != null && e.getId().equals(id)) {
                return e;
            }
        }
        throw new AppException("Оборудование с ID=" + id + " не найдено");
    }

    public List<Equipment> getAllEquipment() throws AppException {
        log.debug("AbstractEquipmentDao.getAllEquipment: получение всего оборудования");
        return new ArrayList<>(equipmentList);
    }

    public Equipment findEquipmentByInventoryNumber(String number) throws AppException {
        log.debug("AbstractEquipmentDao.findEquipmentByInventoryNumber: поиск по инв. номеру " + number);
        for (Equipment e : equipmentList) {
            if (e.getInventoryNumber() != null && e.getInventoryNumber().equals(number)) {
                return e;
            }
        }
        throw new AppException("Оборудование с инв. номером '" + number + "' не найдено");
    }

    public List<Equipment> findEquipmentByAssignee(long assignedToId) throws AppException {
        log.debug("AbstractEquipmentDao.findEquipmentByAssignee: поиск оборудования пользователя ID=" + assignedToId);
        List<Equipment> result = new ArrayList<>();
        for (Equipment e : equipmentList) {
            if (e.getAssignedToId() != null && e.getAssignedToId().equals(assignedToId)) {
                result.add(e);
            }
        }
        return result;
    }

    public void updateEquipment(Equipment eq) throws AppException {
        log.debug("AbstractEquipmentDao.updateEquipment: обновление оборудования ID=" + eq.getId());
        for (int i = 0; i < equipmentList.size(); i++) {
            if (equipmentList.get(i).getId() != null && equipmentList.get(i).getId().equals(eq.getId())) {
                equipmentList.set(i, eq);
                log.info("AbstractEquipmentDao.updateEquipment: оборудование обновлено");
                return;
            }
        }
        throw new AppException("Оборудование с ID=" + eq.getId() + " не найдено для обновления");
    }

    public void deleteEquipment(long id) throws AppException {
        log.debug("AbstractEquipmentDao.deleteEquipment: удаление оборудования ID=" + id);
        for (int i = 0; i < equipmentList.size(); i++) {
            if (equipmentList.get(i).getId() != null && equipmentList.get(i).getId().equals(id)) {
                equipmentList.remove(i);
                log.info("AbstractEquipmentDao.deleteEquipment: оборудование удалено");
                return;
            }
        }
        throw new AppException("Оборудование с ID=" + id + " не найдено для удаления");
    }

    private DataProvider<Equipment> dataProvider;
    public void setDataProvider(DataProvider<Equipment> provider) { this.dataProvider = provider; }
    public void saveToStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.saveAll(this.equipmentList);
    }
    public void loadFromStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        List<Equipment> loaded = dataProvider.loadAll();
        this.equipmentList.clear(); this.equipmentList.addAll(loaded);
        if (!this.equipmentList.isEmpty()) {
            long maxId = 0;
            for (Equipment e : this.equipmentList) { if (e.getId() != null && e.getId() > maxId) maxId = e.getId(); }
            this.nextId = maxId + 1;
        }
    }
    public Equipment loadFromStorageById(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        return dataProvider.loadById(id);
    }
    public void updateInStorage(Equipment entity) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.update(entity);
    }
    public void deleteFromStorage(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.deleteById(id);
    }
}