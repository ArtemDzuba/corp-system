package ru.sfedu.corp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.beans.HistoryContent;
import ru.sfedu.corp.beans.HistoryStatus;
import ru.sfedu.corp.dao.HistoryRepository;
import ru.sfedu.corp.exception.AppException;
import ru.sfedu.corp.util.JsonConverter;
import ru.sfedu.corp.dao.AbstractUserDao;
import ru.sfedu.corp.service.UserService;

import java.time.LocalDateTime;

public class Client {
    private static final Logger log = LogManager.getLogger(Client.class);

    public Client() {
        log.debug("Client[0]: starting application.........");
    }

    private void logBasicSystemInfo() {
        log.info("Launching the application...");
        log.info("Operating System: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        log.info("JRE: " + System.getProperty("java.version"));
        log.info("User Working Directory: " + System.getProperty("user.dir"));
    }

    private void runApplication() {
        log.info("=== Запуск корпоративной системы ===");

        try {
            AbstractUserDao userDao = new AbstractUserDao() {};
            HistoryRepository historyRepo = new HistoryRepository();
            UserService userService = new UserService(userDao, historyRepo);

            log.info("--- Создание пользователей ---");

            User user1 = new User();
            user1.setLogin("ivanov_ii");
            user1.setFullName("Иванов Иван Иванович");
            user1.setRole(UserRole.EMPLOYEE);
            user1.setStatus(UserStatus.ACTIVE);
            user1.setCreatedAt(LocalDateTime.now());
            userService.registerUser(user1);

            User user2 = new User();
            user2.setLogin("petrov_pp");
            user2.setFullName("Петров Петр Петрович");
            user2.setRole(UserRole.MANAGER);
            user2.setStatus(UserStatus.ACTIVE);
            user2.setCreatedAt(LocalDateTime.now());
            userService.registerUser(user2);
            log.info("--- Поиск пользователей ---");

            User found = userService.findUser("ivanov_ii");
            log.info("Найден пользователь: " + found.getFullName() + " (роль: " + found.getRole() + ")");

            log.info("=== Корпоративная система успешно запущена ===");

        } catch (AppException e) {
            log.error("Критическая ошибка при запуске приложения: " + e.getMessage());
            log.error("Приложение не может продолжить работу");
        } catch (Exception e) {
            log.error("Непредвиденная ошибка: " + e.getMessage());
            log.error("Стек ошибки:", e);
        }
    }


    public static void main(String[] args) throws AppException {
        Client client = new Client();
        client.logBasicSystemInfo();
        client.runApplication();
    }

}