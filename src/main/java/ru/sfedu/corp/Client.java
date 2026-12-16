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

            log.info("--- 4. Сохранение в CSV/XML ---");

            CsvDataProvider csvProvider = new CsvDataProvider("data/users.csv");
            userDao.setDataProvider(csvProvider);
            userDao.saveToStorage();
            log.info("Пользователи успешно сохранены в CSV: " + csvProvider.getFilePath());

            XmlDataProvider xmlProvider = new XmlDataProvider("data/users.xml");
            userDao.setDataProvider(xmlProvider);
            userDao.saveToStorage();
            log.info("Пользователи успешно сохранены в XML: " + xmlProvider.getFilePath());

            userDao.loadFromStorage();
            log.info("Пользователи загружены из хранилища. Всего в памяти: " + userDao.getAllUsers().size());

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