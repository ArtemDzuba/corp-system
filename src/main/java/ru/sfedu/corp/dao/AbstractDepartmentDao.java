package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.Department;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDepartmentDao {
    private static final Logger log = LogManager.getLogger(AbstractDepartmentDao.class);
    protected List<Department> departments = new ArrayList<>();
    private int nextId = 1;

    public void addDepartment(Department dept) throws AppException {
        try {
            log.debug("AbstractDepartmentDao.addDepartment: добавление отдела " + dept.getName());
            if (dept.getId() == null) {
                dept.setId(nextId++);
            }
            departments.add(dept);
            log.info("AbstractDepartmentDao.addDepartment: отдел добавлен с ID=" + dept.getId());
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.addDepartment: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить отдел", e);
        }
    }

    public Department getDepartmentById(Integer id) throws AppException {
        log.debug("AbstractDepartmentDao.getDepartmentById: поиск по ID=" + id);
        for (Department d : departments) {
            if (d.getId() != null && d.getId().equals(id)) {
                return d;
            }
        }
        throw new AppException("Отдел с ID=" + id + " не найден");
    }

    public List<Department> getAllDepartments() throws AppException {
        log.debug("AbstractDepartmentDao.getAllDepartments: получение всех отделов");
        return new ArrayList<>(departments);
    }

    public Department findDepartmentByName(String name) throws AppException {
        log.debug("AbstractDepartmentDao.findDepartmentByName: поиск отдела " + name);
        for (Department d : departments) {
            if (d.getName() != null && d.getName().equals(name)) {
                return d;
            }
        }
        throw new AppException("Отдел с названием '" + name + "' не найден");
    }

    public void updateDepartment(Department dept) throws AppException {
        log.debug("AbstractDepartmentDao.updateDepartment: обновление отдела ID=" + dept.getId());
        for (int i = 0; i < departments.size(); i++) {
            if (departments.get(i).getId() != null && departments.get(i).getId().equals(dept.getId())) {
                departments.set(i, dept);
                log.info("AbstractDepartmentDao.updateDepartment: отдел обновлен");
                return;
            }
        }
        throw new AppException("Отдел с ID=" + dept.getId() + " не найден для обновления");
    }

    public void deleteDepartment(Integer id) throws AppException {
        log.debug("AbstractDepartmentDao.deleteDepartment: удаление отдела ID=" + id);
        for (int i = 0; i < departments.size(); i++) {
            if (departments.get(i).getId() != null && departments.get(i).getId().equals(id)) {
                departments.remove(i);
                log.info("AbstractDepartmentDao.deleteDepartment: отдел удален");
                return;
            }
        }
        throw new AppException("Отдел с ID=" + id + " не найден для удаления");
    }
}