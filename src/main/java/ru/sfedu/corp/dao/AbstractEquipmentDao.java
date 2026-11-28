package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Equipment;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractEquipmentDao {
    private static final Logger log = LogManager.getLogger(AbstractEquipmentDao.class);
    protected List<Equipment> equipmentList = new ArrayList<>();

    public void addEquipment(Equipment eq) {
        try {
            log.debug("AbstractEquipmentDao.addEquipment: добавление оборудования " + eq.getInventoryNumber());
            equipmentList.add(eq);
            log.info("AbstractEquipmentDao.addEquipment: оборудование добавлено");
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.addEquipment: ошибка - " + e.getMessage());
        }
    }

    public Equipment findEquipmentByInventoryNumber(String number) {
        try {
            log.debug("AbstractEquipmentDao.findEquipmentByInventoryNumber: поиск по инв. номеру " + number);
            return equipmentList.stream().filter(e -> e.getInventoryNumber().equals(number)).findFirst().orElse(null);
        } catch (Exception e) {
            log.error("AbstractEquipmentDao.findEquipmentByInventoryNumber: ошибка - " + e.getMessage());
            return null;
        }
    }
}