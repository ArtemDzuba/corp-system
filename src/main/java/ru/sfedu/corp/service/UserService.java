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

    public void registerUser(User user) {
        try {
            log.info("UserService: Начинаем регистрацию пользователя " + user.getFullName());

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

        } catch (Exception e) {
            log.error("UserService: Ошибка при регистрации - " + e.getMessage());
        }
    }

    public User findUser(String login) throws AppException {
        log.info("UserService: Поиск пользователя по логину " + login);
        return userDao.findUserByLogin(login);
    }
}