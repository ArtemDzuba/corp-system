package ru.sfedu.corp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.*;
import ru.sfedu.corp.dao.*;
import ru.sfedu.corp.exception.AppException;
import ru.sfedu.corp.service.DocumentService;
import ru.sfedu.corp.service.RequestService;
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

        try (HistoryRepository historyRepo = new HistoryRepository()) {

            AbstractUserDao userDao = new AbstractUserDao() {};
            AbstractDocumentDao documentDao = new AbstractDocumentDao() {};
            AbstractRequestDao requestDao = new AbstractRequestDao() {};

            UserService userService = new UserService(userDao, historyRepo);
            DocumentService documentService = new DocumentService(documentDao, historyRepo);
            RequestService requestService = new RequestService(requestDao, historyRepo);

            log.info("--- 1. Работа с пользователями ---");
            User user1 = new User();
            user1.setLogin("ivanov_ii");
            user1.setFullName("Иванов Иван Иванович");
            user1.setRole(UserRole.EMPLOYEE);
            user1.setStatus(UserStatus.ACTIVE);
            user1.setCreatedAt(LocalDateTime.now());
            userService.registerUser(user1);

            log.info("--- 2. Работа с документами ---");
            Document doc = new Document();
            doc.setTitle("Приказ о премировании");
            doc.setType("ORDER");
            doc.setStatus(DocumentStatus.DRAFT);
            doc.setCreatedAt(LocalDateTime.now());
            documentService.createDocument(doc, user1.getId());

            log.info("--- 3. Работа с заявками ---");
            Request req = new Request();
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

            log.info("4.4. Демонстрация CRUD для одной сущности (User)");
            userDao.setDataProvider(userXmlProvider);
            User loadedUser = userDao.loadFromStorageById(user1.getId());
            log.info("Успешно загружен пользователь по ID: " + loadedUser.getFullName());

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