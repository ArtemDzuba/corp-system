package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public class UserDao {

    private static final Logger log = LogManager.getLogger(UserDao.class);
    private DataProvider<User> dataProvider;

    protected List<User> users = new ArrayList<>();
    private long nextId = 1;

    public void addUser(User user) throws AppException {
        try {
            log.debug("UserDao.addUser: добавление пользователя login=" + user.getLogin());
            if (user.getId() == null) {
                user.setId(nextId++);
            }
            users.add(user);
            log.info("UserDao.addUser: пользователь добавлен с ID=" + user.getId());
        } catch (Exception e) {
            log.error("UserDao.addUser: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить пользователя", e);
        }
    }

    public User getUserById(long id) throws AppException {
        log.debug("UserDao.getUserById: поиск по ID=" + id);
        for (User u : users) {
            if (u.getId() != null && u.getId().equals(id)) {
                return u;
            }
        }
        throw new AppException("Пользователь с ID=" + id + " не найден");
    }

    public List<User> getAllUsers() throws AppException {
        log.debug("UserDao.getAllUsers: получение всех пользователей");
        return new ArrayList<>(users);
    }

    public User findUserByLogin(String login) throws AppException {
        log.debug("UserDao.findUserByLogin: поиск login=" + login);
        for (User u : users) {
            if (u.getLogin() != null && u.getLogin().equals(login)) {
                return u;
            }
        }
        throw new AppException("Пользователь с login=" + login + " не найден");
    }

    public List<User> findUserByFullName(String fullName) throws AppException {
        log.debug("UserDao.findUserByFullName: поиск по ФИО=" + fullName);
        List<User> result = new ArrayList<>();
        for (User u : users) {
            if (u.getFullName() != null && u.getFullName().contains(fullName)) {
                result.add(u);
            }
        }
        return result;
    }

    public List<User> findUsersByDepartment(long departmentId) throws AppException {
        log.debug("UserDao.findUsersByDepartment: поиск пользователей отдела ID=" + departmentId);
        List<User> result = new ArrayList<>();
        for (User u : users) {
            if (u.getDepartmentId() != null && u.getDepartmentId().equals(departmentId)) {
                result.add(u);
            }
        }
        return result;
    }

    public void updateUser(User user) throws AppException {
        log.debug("UserDao.updateUser: обновление пользователя ID=" + user.getId());
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() != null && users.get(i).getId().equals(user.getId())) {
                users.set(i, user);
                log.info("UserDao.updateUser: пользователь обновлен");
                return;
            }
        }
        throw new AppException("Пользователь с ID=" + user.getId() + " не найден для обновления");
    }

    public void deleteUser(long id) throws AppException {
        log.debug("UserDao.deleteUser: удаление пользователя ID=" + id);
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() != null && users.get(i).getId().equals(id)) {
                users.remove(i);
                log.info("UserDao.deleteUser: пользователь удален");
                return;
            }
        }
        throw new AppException("Пользователь с ID=" + id + " не найден для удаления");
    }

    public void setDataProvider(DataProvider<User> provider) {
        this.dataProvider = provider;
        log.info("UserDao: установлен провайдер данных " + provider.getClass().getSimpleName());
    }

    public DataProvider<User> getDataProvider() {
        return dataProvider;
    }

    public void saveToStorage() throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        dataProvider.saveAll(users);
    }

    public void loadFromStorage() throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        List<User> loaded = dataProvider.loadAll();
        users.clear();
        users.addAll(loaded);

        if (!users.isEmpty()) {
            long maxId = 0;
            for (User u : users) {
                if (u.getId() != null && u.getId() > maxId) {
                    maxId = u.getId();
                }
            }
            this.nextId = maxId + 1;
        }

        log.info("UserDao: загружено из хранилища " + loaded.size() + " пользователей");
    }

    public User loadFromStorageById(long id) throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        return dataProvider.loadById(id);
    }

    public void updateInStorage(User user) throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        dataProvider.update(user);
    }

    public void deleteFromStorage(long id) throws AppException {
        if (dataProvider == null) {
            throw new AppException("Провайдер данных не установлен");
        }
        dataProvider.deleteById(id);
    }
}