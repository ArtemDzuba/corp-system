package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Department;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDepartmentDao {
    private static final Logger log = LogManager.getLogger(AbstractDepartmentDao.class);
    protected List<Department> departments = new ArrayList<>();

    public void addDepartment(Department dept) {
        try {
            log.debug("AbstractDepartmentDao.addDepartment: добавление отдела " + dept.getName());
            departments.add(dept);
            log.info("AbstractDepartmentDao.addDepartment: отдел добавлен");
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.addDepartment: ошибка - " + e.getMessage());
        }
    }

    public Department findDepartmentByName(String name) {
        try {
            log.debug("AbstractDepartmentDao.findDepartmentByName: поиск отдела " + name);
            return departments.stream().filter(d -> d.getName().equals(name)).findFirst().orElse(null);
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.findDepartmentByName: ошибка - " + e.getMessage());
            return null;
        }
    }
}