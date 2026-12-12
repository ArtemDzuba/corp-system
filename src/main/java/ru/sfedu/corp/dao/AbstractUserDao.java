package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractUserDao {

    // Создаём логгер для этого класса
    private static final Logger log = LogManager.getLogger(AbstractUserDao.class);

    private int nextId = 1;
    // список пока нет реальной БД
    protected List<User> users = new ArrayList<>();

    public void addUser(User user) throws AppException {
        try {
            log.debug("AbstractUserDao.addUser: добавление пользователя login=" + user.getLogin());
            if (user.getId() == null) {
                user.setId(nextId++);
            }
            users.add(user);
            log.info("AbstractUserDao.addUser: пользователь добавлен с ID=" + user.getId());
        } catch (Exception e) {
            log.error("AbstractUserDao.addUser: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить пользователя", e);
        }
    }

    public User getUserById(Integer id) throws AppException {
        try {
            log.debug("AbstractUserDao.getUserById: поиск по ID=" + id);
            return users.stream()
                    .filter(u -> u.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Пользователь с ID=" + id + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractUserDao.getUserById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска пользователя", e);
        }
    }

    public List<User> getAllUsers() throws AppException {
        try {
            log.debug("AbstractUserDao.getAllUsers: получение всех пользователей");
            return new ArrayList<>(users);
        } catch (Exception e) {
            log.error("AbstractUserDao.getAllUsers: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка пользователей", e);
        }
    }

    public void updateUser(User user) throws AppException {
        try {
            log.debug("AbstractUserDao.updateUser: обновление пользователя ID=" + user.getId());
            boolean updated = false;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId().equals(user.getId())) {
                    users.set(i, user);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Пользователь с ID=" + user.getId() + " не найден для обновления");
            }
            log.info("AbstractUserDao.updateUser: пользователь обновлен");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractUserDao.updateUser: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления пользователя", e);
        }
    }

    public User findUserByLogin(String login) throws AppException {
        try {
            log.debug("AbstractUserDao.findUserByLogin: поиск login=" + login);
            return users.stream()
                    .filter(u -> u.getLogin().equals(login))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Пользователь с login=" + login + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractUserDao.findUserByLogin: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска пользователя", e);
        }
    }

    public List<User> findUserByFullName(String fullName) throws AppException {
        try {
            log.debug("AbstractUserDao.findUserByFullName: поиск по ФИО=" + fullName);
            return users.stream()
                    .filter(u -> u.getFullName().contains(fullName))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractUserDao.findUserByFullName: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска по ФИО", e);
        }
    }

    public List<User> findUsersByDepartment(Integer departmentId) throws AppException {
        try {
            log.debug("AbstractUserDao.findUsersByDepartment: поиск пользователей отдела ID=" + departmentId);
            return users.stream()
                    .filter(u -> u.getDepartmentId() != null && u.getDepartmentId().equals(departmentId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractUserDao.findUsersByDepartment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска пользователей по отделу", e);
        }
    }

    public void deleteUser(Integer id) throws AppException {
        try {
            log.debug("AbstractUserDao.deleteUser: удаление пользователя ID=" + id);
            boolean removed = users.removeIf(u -> u.getId().equals(id));
            if (!removed) {
                throw new AppException("Пользователь с ID=" + id + " не найден для удаления");
            }
            log.info("AbstractUserDao.deleteUser: пользователь удален");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractUserDao.deleteUser: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления пользователя", e);
        }
    }
}