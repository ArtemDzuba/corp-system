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
        try {
            log.debug("AbstractDepartmentDao.getDepartmentById: поиск по ID=" + id);
            return departments.stream()
                    .filter(d -> d.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Отдел с ID=" + id + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.getDepartmentById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска отдела", e);
        }
    }

    public List<Department> getAllDepartments() throws AppException {
        try {
            log.debug("AbstractDepartmentDao.getAllDepartments: получение всех отделов");
            return new ArrayList<>(departments);
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.getAllDepartments: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка отделов", e);
        }
    }

    public Department findDepartmentByName(String name) throws AppException {
        try {
            log.debug("AbstractDepartmentDao.findDepartmentByName: поиск отдела " + name);
            return departments.stream()
                    .filter(d -> d.getName().equals(name))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Отдел с названием '" + name + "' не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.findDepartmentByName: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска отдела", e);
        }
    }

    public void updateDepartment(Department dept) throws AppException {
        try {
            log.debug("AbstractDepartmentDao.updateDepartment: обновление отдела ID=" + dept.getId());
            boolean updated = false;
            for (int i = 0; i < departments.size(); i++) {
                if (departments.get(i).getId().equals(dept.getId())) {
                    departments.set(i, dept);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Отдел с ID=" + dept.getId() + " не найден для обновления");
            }
            log.info("AbstractDepartmentDao.updateDepartment: отдел обновлен");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.updateDepartment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления отдела", e);
        }
    }

    public void deleteDepartment(Integer id) throws AppException {
        try {
            log.debug("AbstractDepartmentDao.deleteDepartment: удаление отдела ID=" + id);
            boolean removed = departments.removeIf(d -> d.getId().equals(id));
            if (!removed) {
                throw new AppException("Отдел с ID=" + id + " не найден для удаления");
            }
            log.info("AbstractDepartmentDao.deleteDepartment: отдел удален");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractDepartmentDao.deleteDepartment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления отдела", e);
        }
    }
}