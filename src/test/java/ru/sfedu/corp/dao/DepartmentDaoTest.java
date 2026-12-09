package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Department;
import ru.sfedu.corp.exception.AppException;

public class DepartmentDaoTest {

    private AbstractDepartmentDao departmentDao;

    @BeforeEach
    void setUp() {
        departmentDao = new AbstractDepartmentDao() {};
    }

    @Test
    @DisplayName("Тест добавления отдела")
    void testAddDepartment() {
        Department dept = new Department();
        dept.setName("IT Отдел");
        assertDoesNotThrow(() -> departmentDao.addDepartment(dept));
        assertNotNull(dept.getId());
    }

    @Test
    @DisplayName("Тест получения отдела по ID")
    void testGetDepartmentById() throws AppException {
        Department dept = new Department();
        dept.setName("HR Отдел");
        departmentDao.addDepartment(dept);

        Department found = departmentDao.getDepartmentById(dept.getId());
        assertEquals("HR Отдел", found.getName());
    }

    @Test
    @DisplayName("Тест удаления отдела")
    void testDeleteDepartment() throws AppException {
        Department dept = new Department();
        dept.setName("Отдел для удаления");
        departmentDao.addDepartment(dept);

        Integer deptId = dept.getId();
        assertDoesNotThrow(() -> departmentDao.deleteDepartment(deptId));
        assertThrows(AppException.class, () -> departmentDao.getDepartmentById(deptId));
    }
}