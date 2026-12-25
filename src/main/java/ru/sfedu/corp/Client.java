package ru.sfedu.corp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.*;
import ru.sfedu.corp.dao.*;
import ru.sfedu.corp.exception.AppException;
import ru.sfedu.corp.service.DocumentService;
import ru.sfedu.corp.service.RequestService;
import ru.sfedu.corp.service.UserService;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Properties;

public class Client {
    private static final Logger log = LogManager.getLogger(Client.class);

    public Client() {
        log.debug("Client: запуск приложения...");
    }

    private void logBasicSystemInfo() {
        log.info("Launching the application...");
        log.info("Operating System: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        log.info("JRE: " + System.getProperty("java.version"));
        log.info("User Working Directory: " + System.getProperty("user.dir"));
    }

    private Properties loadConfig() {
        Properties config = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                config.load(in);
                log.info("Конфигурация успешно загружена из config.properties");
            } else {
                log.warn("Файл config.properties не найден, используются значения по умолчанию");
            }
        } catch (Exception e) {
            log.error("Ошибка загрузки конфигурации: " + e.getMessage());
        }
        return config;
    }

    private void runApplication() {
        log.info("=== Запуск корпоративной системы ===");

        Properties config = loadConfig();

        log.info("--- 0. Инициализация подключения к реляционной БД (JDBC) ---");
        DatabaseConnection dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try {
            dbInitializer.initialize();
        } catch (AppException e) {
            log.error("⚠️ Ошибка инициализации БД: " + e.getMessage());
            log.error("💡 Продолжаем работу. JDBC может не работать, но CSV/XML провайдеры будут функционировать.");
        }

        UserDaoJdbc userDaoJdbc = new UserDaoJdbc(dbConnection);

        try (HistoryRepository historyRepo = new HistoryRepository()) {

            UserDao userDao = new UserDao();
            DocumentDao documentDao = new DocumentDao();
            RequestDao requestDao = new RequestDao();

            UserService userService = new UserService(userDao, historyRepo);
            DocumentService documentService = new DocumentService(documentDao, historyRepo);
            RequestService requestService = new RequestService(requestDao, historyRepo);

            log.info("--- 1. Работа с пользователями (In-Memory) ---");
            User user1 = new User();
            user1.setLogin("ivanov_ii");
            user1.setFullName("Иванов Иван Иванович");
            user1.setRole(UserRole.EMPLOYEE);
            user1.setStatus(UserStatus.ACTIVE);
            user1.setCreatedAt(LocalDateTime.now());
            userService.registerUser(user1);

            user1.setId(1L);

            log.info("--- 2. Работа с документами ---");
            Document doc = new Document();
            doc.setId(1L);
            doc.setTitle("Приказ о премировании");
            doc.setType("ORDER");
            doc.setStatus(DocumentStatus.DRAFT);
            doc.setCreatedAt(LocalDateTime.now());
            documentService.createDocument(doc, user1.getId());

            log.info("--- 3. Работа с заявками ---");
            Request req = new Request();
            req.setId(1L);
            req.setType(RequestType.VACATION);
            req.setStatus(RequestStatus.SUBMITTED);
            req.setTitle("Заявление на отпуск");
            req.setCreatedAt(LocalDateTime.now());
            requestService.submitRequest(req, user1.getId());

            log.info("--- 4. Демонстрация сохранения в постоянное хранилище (CSV/XML) ---");

            log.info("4.1. Сохранение Пользователей (CSV/XML)");
            CsvDataProvider<User> userCsvProvider = new CsvDataProvider<>(
                    "data/users.csv", User.class, "login", "fullName", "email", "role", "status", "departmentId");
            userDao.setDataProvider(userCsvProvider);
            userDao.saveToStorage();
            log.info("Пользователи сохранены в CSV: " + userCsvProvider.getFilePath());

            XmlDataProvider<User> userXmlProvider = new XmlDataProvider<>("data/users.xml", User.class);
            userDao.setDataProvider(userXmlProvider);
            userDao.saveToStorage();
            log.info("Пользователи сохранены в XML: " + userXmlProvider.getFilePath());

            log.info("4.2. Сохранение Документов (CSV/XML)");
            CsvDataProvider<Document> docCsvProvider = new CsvDataProvider<>(
                    "data/documents.csv", Document.class, "title", "type", "status", "ownerId", "createdById");
            documentDao.setDataProvider(docCsvProvider);
            documentDao.saveToStorage();
            log.info("Документы сохранены в CSV: " + docCsvProvider.getFilePath());

            XmlDataProvider<Document> docXmlProvider = new XmlDataProvider<>("data/documents.xml", Document.class);
            documentDao.setDataProvider(docXmlProvider);
            documentDao.saveToStorage();
            log.info("Документы сохранены в XML: " + docXmlProvider.getFilePath());

            log.info("4.3. Сохранение Заявок (CSV/XML)");
            CsvDataProvider<Request> reqCsvProvider = new CsvDataProvider<>(
                    "data/requests.csv", Request.class, "title", "type", "status", "authorId");
            requestDao.setDataProvider(reqCsvProvider);
            requestDao.saveToStorage();
            log.info("Заявки сохранены в CSV: " + reqCsvProvider.getFilePath());

            XmlDataProvider<Request> reqXmlProvider = new XmlDataProvider<>("data/requests.xml", Request.class);
            requestDao.setDataProvider(reqXmlProvider);
            requestDao.saveToStorage();
            log.info("Заявки сохранены в XML: " + reqXmlProvider.getFilePath());

            log.info("4.4. Демонстрация CRUD для одной сущности (User) из XML");
            userDao.setDataProvider(userXmlProvider);
            User loadedUser = userDao.loadFromStorageById(user1.getId());
            log.info("Успешно загружен пользователь по ID: " + loadedUser.getFullName());

            log.info("--- 5. Демонстрация полноценной работы с реляционной БД (JDBC) ---");
            try {
                User jdbcUser = new User();
                jdbcUser.setLogin("jdbc_test_user" + System.currentTimeMillis());
                jdbcUser.setFullName("Тестовый Пользователь JDBC");
                jdbcUser.setEmail("jdbc@test.com");
                jdbcUser.setRole(UserRole.EMPLOYEE);
                jdbcUser.setStatus(UserStatus.ACTIVE);

                User savedJdbcUser = userDaoJdbc.save(jdbcUser);
                log.info("✅ Успешно сохранен в БД через JDBC. Присвоен ID: " + savedJdbcUser.getId());

                User foundJdbcUser = userDaoJdbc.findById(savedJdbcUser.getId());
                log.info("✅ Успешно найден в БД через JDBC. Имя: " + foundJdbcUser.getFullName());

            } catch (AppException e) {
                log.error("❌ Ошибка работы с JDBC: " + e.getMessage());
                log.error("💡 Подсказка: Убедитесь, что PostgreSQL запущен, создана БД 'corp', и в config.properties указаны верные логин/пароль.");
            }

            log.info("=== Корпоративная система успешно выполнила сценарий ===");

        } catch (AppException e) {
            log.error("Критическая ошибка при выполнении сценария: " + e.getMessage());
        } catch (Exception e) {
            log.error("Непредвиденная ошибка: " + e.getMessage());
            log.error("Стек ошибки:", e);
        }
    }

    public static void main(String[] args) {
        Client client = new Client();
        client.logBasicSystemInfo();
        client.runApplication();
    }
}