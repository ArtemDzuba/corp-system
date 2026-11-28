package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.User;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractUserDao {

    // Создаём логгер для этого класса
    private static final Logger log = LogManager.getLogger(AbstractUserDao.class);

    // список пока нет реальной БД
    protected List<User> users = new ArrayList<>();

    public void addUser(User user) {
        try {
            log.debug("AbstractUserDao.addUser: начинаем добавление пользователя с login=" + user.getLogin());
            users.add(user);
            log.info("AbstractUserDao.addUser: пользователь " + user.getFullName() + " успешно добавлен");
        } catch (Exception e) {
            log.error("AbstractUserDao.addUser: ошибка при добавлении пользователя - " + e.getMessage());
        }
    }

    public void deleteUser(String login) {
        try {
            log.debug("AbstractUserDao.deleteUser: начинаем удаление пользователя login=" + login);
            users.removeIf(u -> u.getLogin().equals(login));
            log.info("AbstractUserDao.deleteUser: пользователь удален");
        } catch (Exception e) {
            log.error("AbstractUserDao.deleteUser: ошибка при удалении - " + e.getMessage());
        }
    }

    public void updateUser(User user) {
        try {
            log.debug("AbstractUserDao.updateUser: начинаем обновление пользователя login=" + user.getLogin());
            // Простая логика обновления
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getLogin().equals(user.getLogin())) {
                    users.set(i, user);
                    break;
                }
            }
            log.info("AbstractUserDao.updateUser: пользователь обновлен");
        } catch (Exception e) {
            log.error("AbstractUserDao.updateUser: ошибка при обновлении - " + e.getMessage());
        }
    }

    public User findUserByLogin(String login) {
        try {
            log.debug("AbstractUserDao.findUserByLogin: поиск пользователя login=" + login);
            return users.stream()
                    .filter(u -> u.getLogin().equals(login))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            log.error("AbstractUserDao.findUserByLogin: ошибка при поиске - " + e.getMessage());
            return null;
        }
    }

    public List<User> findUserByFullName(String fullName) {
        try {
            log.debug("AbstractUserDao.findUserByFullName: поиск по ФИО=" + fullName);
            return users.stream()
                    .filter(u -> u.getFullName().contains(fullName))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractUserDao.findUserByFullName: ошибка при поиске - " + e.getMessage());
            return new ArrayList<>();
        }
    }
}