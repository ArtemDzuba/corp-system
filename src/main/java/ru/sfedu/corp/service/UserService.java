package ru.sfedu.corp.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.HistoryContent;
import ru.sfedu.corp.beans.HistoryStatus;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.dao.AbstractUserDao;
import ru.sfedu.corp.dao.HistoryRepository;
import ru.sfedu.corp.exception.AppException;
import ru.sfedu.corp.util.JsonConverter;

public class UserService {
    private static final Logger log = LogManager.getLogger(UserService.class);

    private final AbstractUserDao userDao;
    private final HistoryRepository historyRepo;

    public UserService(AbstractUserDao userDao, HistoryRepository historyRepo) {
        this.userDao = userDao;
        this.historyRepo = historyRepo;
    }

    public void registerUser(User user) throws AppException {
        try {
            log.info("UserService: Начинаем регистрацию пользователя " + (user != null ? user.getFullName() : "null"));

            if (user == null) {
                throw new AppException("Объект пользователя не может быть null");
            }
            if (user.getLogin() == null || user.getLogin().trim().isEmpty()) {
                throw new AppException("Логин пользователя не может быть пустым");
            }
            if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
                throw new AppException("ФИО пользователя не может быть пустым");
            }

            userDao.addUser(user);

            String userJson = JsonConverter.objectToJson(user);
            HistoryContent history = new HistoryContent(
                    "User",
                    "system_admin",
                    "registerUser",
                    userJson,
                    HistoryStatus.SUCCESS
            );
            historyRepo.saveHistory(history);

            log.info("UserService: Пользователь зарегистрирован и записан в историю");

        } catch (AppException e) {
            log.error("UserService: Ошибка валидации или сохранения - " + e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("UserService: Непредвиденная ошибка - " + e.getMessage());
            throw new AppException("Ошибка при регистрации пользователя", e);
        }
    }

    public User findUser(String login) throws AppException {
        log.info("UserService: Поиск пользователя по логину " + login);
        if (login == null || login.trim().isEmpty()) {
            throw new AppException("Логин для поиска не может быть пустым");
        }

        return userDao.findUserByLogin(login);
    }
}