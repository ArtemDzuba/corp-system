package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Department;
import ru.sfedu.corp.exception.AppException;

import java.util.List;

public class DepartmentDaoTest {

    private AbstractDepartmentDao departmentDao;

    @BeforeEach
    void setUp() {
        departmentDao = new AbstractDepartmentDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление отдела")
    void testAddDepartment() {
        Department dept = new Department();
        dept.setName("IT Отдел");
        assertDoesNotThrow(() -> departmentDao.addDepartment(dept));
        assertNotNull(dept.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких отделов")
    void testAddMultipleDepartments() throws AppException {
        Department dept1 = new Department();
        dept1.setName("IT");
        departmentDao.addDepartment(dept1);

        Department dept2 = new Department();
        dept2.setName("HR");
        departmentDao.addDepartment(dept2);

        Department dept3 = new Department();
        dept3.setName("Finance");
        departmentDao.addDepartment(dept3);

        List<Department> allDepts = departmentDao.getAllDepartments();
        assertEquals(3, allDepts.size());
    }

    // === READ ===

    @Test
    @DisplayName("Позитивный тест: получение отдела по ID")
    void testGetDepartmentById() throws AppException {
        Department dept = new Department();
        dept.setName("HR Отдел");
        departmentDao.addDepartment(dept);

        Department found = departmentDao.getDepartmentById(dept.getId());
        assertEquals("HR Отдел", found.getName());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех отделов")
    void testGetAllDepartments() throws AppException {
        Department dept1 = new Department();
        dept1.setName("IT");
        departmentDao.addDepartment(dept1);

        Department dept2 = new Department();
        dept2.setName("HR");
        departmentDao.addDepartment(dept2);

        List<Department> allDepts = departmentDao.getAllDepartments();
        assertEquals(2, allDepts.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск отдела по названию")
    void testFindDepartmentByName() throws AppException {
        Department dept1 = new Department();
        dept1.setName("IT");
        departmentDao.addDepartment(dept1);

        Department dept2 = new Department();
        dept2.setName("HR");
        departmentDao.addDepartment(dept2);

        Department found = departmentDao.findDepartmentByName("IT");
        assertNotNull(found);
        assertEquals("IT", found.getName());
    }


    @Test
    @DisplayName("Позитивный тест: обновление отдела")
    void testUpdateDepartment() throws AppException {
        Department dept = new Department();
        dept.setName("Старое название");
        departmentDao.addDepartment(dept);

        dept.setName("Новое название");
        assertDoesNotThrow(() -> departmentDao.updateDepartment(dept));

        Department updated = departmentDao.getDepartmentById(dept.getId());
        assertEquals("Новое название", updated.getName());
    }


    @Test
    @DisplayName("Позитивный тест: удаление отдела")
    void testDeleteDepartment() throws AppException {
        Department dept = new Department();
        dept.setName("Отдел для удаления");
        departmentDao.addDepartment(dept);

        Integer deptId = dept.getId();
        assertDoesNotThrow(() -> departmentDao.deleteDepartment(deptId));
        assertThrows(AppException.class, () -> departmentDao.getDepartmentById(deptId));
    }


    @Test
    @DisplayName("Негативный тест: поиск несуществующего отдела по ID")
    void testGetDepartmentByIdNotFound() {
        assertThrows(AppException.class, () -> departmentDao.getDepartmentById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего отдела по названию")
    void testFindDepartmentByNameNotFound() {
        assertThrows(AppException.class, () -> departmentDao.findDepartmentByName("Несуществующий"));
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего отдела")
    void testUpdateNonExistentDepartment() {
        Department dept = new Department();
        dept.setId(999);
        dept.setName("Фейковый");

        assertThrows(AppException.class, () -> departmentDao.updateDepartment(dept));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего отдела")
    void testDeleteNonExistentDepartment() {
        assertThrows(AppException.class, () -> departmentDao.deleteDepartment(999));
    }
}