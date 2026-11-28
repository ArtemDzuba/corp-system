package ru.sfedu.corp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.beans.HistoryContent;
import ru.sfedu.corp.beans.HistoryStatus;
import ru.sfedu.corp.dao.HistoryRepository;
import ru.sfedu.corp.util.JsonConverter;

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

    // НОВЫЙ МЕТОД ДЛЯ ПРОВЕРКИ DAO
    private void testDaos() {
        log.info("=== Начало тестирования DAO ===");

        // Создаём анонимный класс на основе абстрактного (т.к. он abstract, мы не можем сделать new AbstractUserDao())
        var userDao = new ru.sfedu.corp.dao.AbstractUserDao() {};

        User user = new User();
        user.setLogin("admin");
        user.setFullName("Иванов Иван Иванович");
        user.setRole(UserRole.ADMIN);
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());

        userDao.addUser(user);
        User found = userDao.findUserByLogin("admin");
        log.info("Найден пользователь: " + (found != null ? found.getFullName() : "не найден"));

        log.info("=== Конец тестирования DAO ===");
    }

    private void testEnvConfig() {
        log.info("=== Проверка переменных окружения ===");
        log.info("app.name = " + EnvConfig.getString(Constants.APP_NAME));
        log.info("app.db.path = " + EnvConfig.getString(Constants.PATH_TO_DB));
        log.info("app.log.max_size = " + EnvConfig.getString(Constants.MAX_LOG_SIZE));
        log.info("=== Конец проверки ===");
    }

    private void testMongoHistory() {
        log.info("=== Проверка истории изменений (Лаба 4) ===");

        try {
            // Создаём объект User
            User user = new User();
            user.setLogin("test_user");
            user.setFullName("Петров Петр Петрович");

            // Конвертируем в JSON
            String userJson = JsonConverter.objectToJson(user);
            log.info("JSON объекта: " + userJson);

            // Создаём запись истории
            HistoryContent history = new HistoryContent(
                    "User",
                    "system",
                    "updateUser",
                    userJson,
                    HistoryStatus.SUCCESS
            );

            // Сохраняем в MongoDB
            HistoryRepository repo = new HistoryRepository();
            repo.saveHistory(history);

            log.info("Объект успешно сохранён в историю!");

        } catch (Exception e) {
            log.error("Ошибка при тестировании MongoDB: " + e.getMessage());
        }

        log.info("=== Конец проверки ===");
    }

    public static void main(String[] args) {
        Client client = new Client();
//        client.logBasicSystemInfo();
//        client.testDaos();
//        client.testEnvConfig();
        client.testMongoHistory();
    }
}