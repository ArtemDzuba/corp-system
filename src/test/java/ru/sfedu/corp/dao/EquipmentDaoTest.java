package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Equipment;
import ru.sfedu.corp.beans.EquipmentStatus;
import ru.sfedu.corp.exception.AppException;

public class EquipmentDaoTest {

    private AbstractEquipmentDao equipmentDao;

    @BeforeEach
    void setUp() {
        equipmentDao = new AbstractEquipmentDao() {};
    }

    @Test
    @DisplayName("Тест добавления оборудования")
    void testAddEquipment() {
        Equipment eq = new Equipment();
        eq.setInventoryNumber("INV-001");
        eq.setName("Ноутбук Dell");
        eq.setStatus(EquipmentStatus.IN_STOCK);
        assertDoesNotThrow(() -> equipmentDao.addEquipment(eq));
        assertNotNull(eq.getId());
    }

    @Test
    @DisplayName("Тест поиска оборудования по инвентарному номеру")
    void testFindEquipmentByInventoryNumber() throws AppException {
        Equipment eq = new Equipment();
        eq.setInventoryNumber("INV-002");
        eq.setName("Монитор LG");
        equipmentDao.addEquipment(eq);

        Equipment found = equipmentDao.findEquipmentByInventoryNumber("INV-002");
        assertEquals("Монитор LG", found.getName());
    }
}