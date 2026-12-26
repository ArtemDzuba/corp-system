package ru.sfedu.corp.dao;

import org.junit.jupiter.api.*;
import ru.sfedu.corp.beans.Equipment;
import ru.sfedu.corp.beans.EquipmentStatus;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EquipmentDaoIntegrationTest {

    private static final String CSV_FILE = "data/equipment.csv";
    private static final String XML_FILE = "data/equipment.xml";

    private static EquipmentDao dao;
    private static DatabaseConnection dbConnection;
    private static CsvDataProvider<Equipment> csvProvider;
    private static XmlDataProvider<Equipment> xmlProvider;
    private static JdbcDataProvider<Equipment> jdbcProvider;

    @BeforeAll
    static void setUpAll() throws Exception {
        dao = new EquipmentDao();

        Properties config = new Properties();
        try (InputStream in = EquipmentDaoIntegrationTest.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        }
        dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try { dbInitializer.initialize(); } catch (Exception ignored) {}

        csvProvider = new CsvDataProvider<>(CSV_FILE, Equipment.class,
                "inventoryNumber", "name", "type", "status", "assignedAt", "confirmedAt", "assignedToId");
        xmlProvider = new XmlDataProvider<>(XML_FILE, Equipment.class);

        EquipmentDaoJdbc jdbcDao = new EquipmentDaoJdbc(dbConnection);
        jdbcProvider = new JdbcDataProvider<>(jdbcDao, "equipment");

        dao.setDataProvider(new CompositeDataProvider<>(jdbcProvider, csvProvider, xmlProvider));

        try { dao.loadFromStorage(); } catch (Exception ignored) {}
        System.out.println("📥 Загружено единиц оборудования: " + dao.getAllEquipment().size());
    }


    private Equipment createEquipment(String uniqueInvNumber, String name, String type, EquipmentStatus status) {
        Equipment e = new Equipment();
        e.setInventoryNumber(uniqueInvNumber);
        e.setName(name);
        e.setType(type);
        e.setStatus(status);
        e.setAssignedToId(1L);
        e.setAssignedAt(LocalDateTime.now());
        e.setConfirmedAt(LocalDateTime.now());
        return e;
    }

    @Test @Order(1) @DisplayName("CREATE: Добавление оборудования")
    void testCreate() throws AppException {
        String uniqueInv = "INV-TEST-" + System.currentTimeMillis();
        Equipment e = createEquipment(uniqueInv, "Ноутбук", "LAPTOP", EquipmentStatus.AVAILABLE);

        int beforeCount = dao.getAllEquipment().size();
        dao.addEquipment(e);
        dao.saveToStorage();
        int afterCount = dao.getAllEquipment().size();

        assertEquals(beforeCount + 1, afterCount);
        assertNotNull(e.getId());
        System.out.println("✅ CREATE: Оборудование добавлено с ID=" + e.getId() + ". Всего: " + afterCount);
    }

    @Test @Order(2) @DisplayName("READ: Чтение оборудования")
    void testRead() throws AppException {
        String uniqueInv = "INV-READ-" + System.currentTimeMillis();
        Equipment e = createEquipment(uniqueInv, "Монитор", "MONITOR", EquipmentStatus.AVAILABLE);

        dao.addEquipment(e);
        dao.saveToStorage();

        Equipment found = dao.getEquipmentById(e.getId());

        assertNotNull(found);
        assertEquals("Монитор", found.getName());
        assertEquals("MONITOR", found.getType());
        System.out.println("✅ READ: Оборудование с ID=" + found.getId() + " прочитано.");
    }

    @Test @Order(3) @DisplayName("UPDATE: Обновление оборудования")
    void testUpdate() throws AppException {
        String uniqueInv = "INV-UPD-" + System.currentTimeMillis();
        Equipment e = createEquipment(uniqueInv, "Клавиатура", "KEYBOARD", EquipmentStatus.AVAILABLE);

        dao.addEquipment(e);
        dao.saveToStorage();

        e.setName("Клавиатура Mechanical");
        e.setStatus(EquipmentStatus.ASSIGNED);
        e.setType("MECHANICAL_KEYBOARD");

        dao.updateEquipment(e);
        dao.saveToStorage();

        Equipment updated = dao.getEquipmentById(e.getId());
        assertEquals(EquipmentStatus.ASSIGNED, updated.getStatus());
        assertEquals("Клавиатура Mechanical", updated.getName());
        System.out.println("✅ UPDATE: Оборудование с ID=" + e.getId() + " обновлено.");
    }

    @Test @Order(4) @DisplayName("DELETE: Удаление оборудования")
    void testDelete() throws AppException {
        String uniqueInv = "INV-DEL-" + System.currentTimeMillis();
        Equipment e = createEquipment(uniqueInv, "Мышь", "MOUSE", EquipmentStatus.AVAILABLE);

        dao.addEquipment(e);
        dao.saveToStorage();

        Long idToDelete = e.getId();
        int beforeCount = dao.getAllEquipment().size();

        dao.deleteEquipment(idToDelete);
        dao.saveToStorage();

        int afterCount = dao.getAllEquipment().size();
        assertEquals(beforeCount - 1, afterCount);

        assertThrows(AppException.class, () -> dao.getEquipmentById(idToDelete));
        System.out.println("✅ DELETE: Оборудование с ID=" + idToDelete + " удалено. Осталось: " + afterCount);
    }

    @AfterAll
    static void cleanup() {
        int finalCount = 0;
        try {
            finalCount = dao.getAllEquipment().size();
        } catch (Exception e) {
            finalCount = -1;
        }
        System.out.println("Финальное количество оборудования: " + (finalCount >= 0 ? finalCount : "не удалось получить"));
        System.out.println("Проверьте БД и файлы: " + new File(CSV_FILE).getAbsolutePath());
        System.out.println("✅ Тесты Equipment завершены!");
    }
}