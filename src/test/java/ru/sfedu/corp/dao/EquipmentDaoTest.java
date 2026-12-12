package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Equipment;
import ru.sfedu.corp.beans.EquipmentStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.List;

public class EquipmentDaoTest {

    private AbstractEquipmentDao equipmentDao;

    @BeforeEach
    void setUp() {
        equipmentDao = new AbstractEquipmentDao() {};
    }


    @Test
    @DisplayName("Позитивный тест: добавление оборудования")
    void testAddEquipment() {
        Equipment eq = new Equipment();
        eq.setInventoryNumber("INV-001");
        eq.setName("Ноутбук Dell");
        eq.setStatus(EquipmentStatus.IN_STOCK);
        assertDoesNotThrow(() -> equipmentDao.addEquipment(eq));
        assertNotNull(eq.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких единиц оборудования")
    void testAddMultipleEquipment() throws AppException {
        Equipment eq1 = new Equipment();
        eq1.setInventoryNumber("INV-001");
        eq1.setName("Ноутбук");
        eq1.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq1);

        Equipment eq2 = new Equipment();
        eq2.setInventoryNumber("INV-002");
        eq2.setName("Монитор");
        eq2.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq2);

        Equipment eq3 = new Equipment();
        eq3.setInventoryNumber("INV-003");
        eq3.setName("Клавиатура");
        eq3.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq3);

        List<Equipment> all = equipmentDao.getAllEquipment();
        assertEquals(3, all.size());
    }


    @Test
    @DisplayName("Позитивный тест: получение оборудования по ID")
    void testGetEquipmentById() throws AppException {
        Equipment eq = new Equipment();
        eq.setInventoryNumber("INV-010");
        eq.setName("Мышь");
        eq.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq);

        Equipment found = equipmentDao.getEquipmentById(eq.getId());
        assertEquals("Мышь", found.getName());
    }

    @Test
    @DisplayName("Позитивный тест: получение всего оборудования")
    void testGetAllEquipment() throws AppException {
        Equipment eq1 = new Equipment();
        eq1.setInventoryNumber("INV-001");
        eq1.setName("Ноутбук");
        eq1.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq1);

        Equipment eq2 = new Equipment();
        eq2.setInventoryNumber("INV-002");
        eq2.setName("Монитор");
        eq2.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq2);

        List<Equipment> all = equipmentDao.getAllEquipment();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск оборудования по инвентарному номеру")
    void testFindEquipmentByInventoryNumber() throws AppException {
        Equipment eq = new Equipment();
        eq.setInventoryNumber("INV-002");
        eq.setName("Монитор LG");
        eq.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq);

        Equipment found = equipmentDao.findEquipmentByInventoryNumber("INV-002");
        assertEquals("Монитор LG", found.getName());
    }

    @Test
    @DisplayName("Позитивный тест: поиск оборудования по пользователю")
    void testFindEquipmentByAssignee() throws AppException {
        Integer assignedToId = 1;

        Equipment eq1 = new Equipment();
        eq1.setInventoryNumber("INV-100");
        eq1.setName("Ноутбук");
        eq1.setStatus(EquipmentStatus.ASSIGNED);
        eq1.setAssignedToId(assignedToId);
        equipmentDao.addEquipment(eq1);

        Equipment eq2 = new Equipment();
        eq2.setInventoryNumber("INV-101");
        eq2.setName("Монитор");
        eq2.setStatus(EquipmentStatus.ASSIGNED);
        eq2.setAssignedToId(assignedToId);
        equipmentDao.addEquipment(eq2);

        Equipment eq3 = new Equipment();
        eq3.setInventoryNumber("INV-102");
        eq3.setName("Клавиатура");
        eq3.setStatus(EquipmentStatus.ASSIGNED);
        eq3.setAssignedToId(2); // Другой пользователь
        equipmentDao.addEquipment(eq3);

        List<Equipment> userEquipment = equipmentDao.findEquipmentByAssignee(assignedToId);
        assertEquals(2, userEquipment.size());
    }


    @Test
    @DisplayName("Позитивный тест: обновление оборудования")
    void testUpdateEquipment() throws AppException {
        Equipment eq = new Equipment();
        eq.setInventoryNumber("INV-020");
        eq.setName("Старое имя");
        eq.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq);

        eq.setName("Новое имя");
        eq.setStatus(EquipmentStatus.IN_REPAIR);
        assertDoesNotThrow(() -> equipmentDao.updateEquipment(eq));

        Equipment updated = equipmentDao.getEquipmentById(eq.getId());
        assertEquals("Новое имя", updated.getName());
        assertEquals(EquipmentStatus.IN_REPAIR, updated.getStatus());
    }


    @Test
    @DisplayName("Позитивный тест: удаление оборудования")
    void testDeleteEquipment() throws AppException {
        Equipment eq = new Equipment();
        eq.setInventoryNumber("INV-030");
        eq.setName("Для удаления");
        eq.setStatus(EquipmentStatus.IN_STOCK);
        equipmentDao.addEquipment(eq);

        Integer eqId = eq.getId();
        assertDoesNotThrow(() -> equipmentDao.deleteEquipment(eqId));
        assertThrows(AppException.class, () -> equipmentDao.getEquipmentById(eqId));
    }


    @Test
    @DisplayName("Негативный тест: поиск несуществующего оборудования по ID")
    void testGetEquipmentByIdNotFound() {
        assertThrows(AppException.class, () -> equipmentDao.getEquipmentById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск по несуществующему инвентарному номеру")
    void testFindEquipmentByInventoryNumberNotFound() {
        assertThrows(AppException.class, () ->
                equipmentDao.findEquipmentByInventoryNumber("INV-NONEXISTENT"));
    }

    @Test
    @DisplayName("Негативный тест: поиск оборудования несуществующего пользователя")
    void testFindEquipmentByAssigneeNotFound() throws AppException {
        List<Equipment> equipment = equipmentDao.findEquipmentByAssignee(999);
        assertEquals(0, equipment.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего оборудования")
    void testUpdateNonExistentEquipment() {
        Equipment eq = new Equipment();
        eq.setId(999);
        eq.setInventoryNumber("INV-FAKE");
        eq.setName("Фейковое");

        assertThrows(AppException.class, () -> equipmentDao.updateEquipment(eq));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего оборудования")
    void testDeleteNonExistentEquipment() {
        assertThrows(AppException.class, () -> equipmentDao.deleteEquipment(999));
    }
}