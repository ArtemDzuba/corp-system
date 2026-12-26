package ru.sfedu.corp.cli;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.*;
import ru.sfedu.corp.dao.*;
import ru.sfedu.corp.exception.AppException;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;

public class CliApplication {
    private static final Logger log = LogManager.getLogger(CliApplication.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final DepartmentDao departmentDao;
    private final UserDao userDao;
    private final DocumentDao documentDao;
    private final RequestDao requestDao;
    private final EquipmentDao equipmentDao;
    private final NotificationDao notificationDao;

    private final Scanner scanner;
    private volatile boolean running = true;

    public CliApplication() throws AppException {
        this.scanner = new Scanner(System.in);

        Properties config = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) config.load(in);
        } catch (Exception e) {
            log.warn("Не удалось загрузить config.properties");
        }

        DatabaseConnection dbConnection = new DatabaseConnection(config);
        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        dbInitializer.initialize();

        departmentDao = initDepartmentDao(dbConnection);
        userDao = initUserDao(dbConnection);
        documentDao = initDocumentDao(dbConnection);
        requestDao = initRequestDao(dbConnection);
        equipmentDao = initEquipmentDao(dbConnection);
        notificationDao = initNotificationDao(dbConnection);

        departmentDao.loadFromStorage();
        userDao.loadFromStorage();
        documentDao.loadFromStorage();
        requestDao.loadFromStorage();
        equipmentDao.loadFromStorage();
        notificationDao.loadFromStorage();

        log.info("CLI: все данные загружены из хранилищ");
    }


    private DepartmentDao initDepartmentDao(DatabaseConnection db) {
        DepartmentDao dao = new DepartmentDao();
        dao.setDataProvider(new CompositeDataProvider<>(
                new JdbcDataProvider<>(new DepartmentDaoJdbc(db), "department"),
                new CsvDataProvider<>("data/departments.csv", Department.class, "name"),
                new XmlDataProvider<>("data/departments.xml", Department.class)));
        return dao;
    }

    private UserDao initUserDao(DatabaseConnection db) {
        UserDao dao = new UserDao();
        dao.setDataProvider(new CompositeDataProvider<>(
                new JdbcDataProvider<>(new UserDaoJdbc(db), "user_entity"),
                new CsvDataProvider<>("data/users.csv", User.class,
                        "login", "passwordHash", "fullName", "email", "phone", "birthDate",
                        "position", "role", "status", "departmentId", "createdAt", "updatedAt"),
                new XmlDataProvider<>("data/users.xml", User.class)));
        return dao;
    }

    private DocumentDao initDocumentDao(DatabaseConnection db) {
        DocumentDao dao = new DocumentDao();
        dao.setDataProvider(new CompositeDataProvider<>(
                new JdbcDataProvider<>(new DocumentDaoJdbc(db), "document"),
                new CsvDataProvider<>("data/documents.csv", Document.class,
                        "title", "type", "status", "template", "archived", "fileUrl",
                        "ownerId", "createdById", "comment", "signature", "signedAt",
                        "createdAt", "updatedAt"),
                new XmlDataProvider<>("data/documents.xml", Document.class)));
        return dao;
    }

    private RequestDao initRequestDao(DatabaseConnection db) {
        RequestDao dao = new RequestDao();
        dao.setDataProvider(new CompositeDataProvider<>(
                new JdbcDataProvider<>(new RequestDaoJdbc(db), "request"),
                new CsvDataProvider<>("data/requests.csv", Request.class,
                        "title", "type", "status", "description", "authorId",
                        "startDate", "endDate", "createdAt", "updatedAt"),
                new XmlDataProvider<>("data/requests.xml", Request.class)));
        return dao;
    }

    private EquipmentDao initEquipmentDao(DatabaseConnection db) {
        EquipmentDao dao = new EquipmentDao();
        dao.setDataProvider(new CompositeDataProvider<>(
                new JdbcDataProvider<>(new EquipmentDaoJdbc(db), "equipment"),
                new CsvDataProvider<>("data/equipment.csv", Equipment.class,
                        "inventoryNumber", "name", "type", "status",
                        "assignedAt", "confirmedAt", "assignedToId"),
                new XmlDataProvider<>("data/equipment.xml", Equipment.class)));
        return dao;
    }

    private NotificationDao initNotificationDao(DatabaseConnection db) {
        NotificationDao dao = new NotificationDao();
        dao.setDataProvider(new CompositeDataProvider<>(
                new JdbcDataProvider<>(new NotificationDaoJdbc(db), "notification"),
                new CsvDataProvider<>("data/notifications.csv", Notification.class,
                        "recipientId", "message", "read", "createdAt"),
                new XmlDataProvider<>("data/notifications.xml", Notification.class)));
        return dao;
    }


    public void run() {
        printWelcome();

        while (running) {
            System.out.print("\nCLI> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) continue;

            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();
            String[] args = new String[parts.length - 1];
            System.arraycopy(parts, 1, args, 0, args.length);

            try {
                processCommand(command, args);
            } catch (Exception e) {
                System.err.println("❌ Ошибка: " + e.getMessage());
                log.error("Ошибка выполнения команды: " + e.getMessage());
            }
        }

        System.out.println("👋 До свидания!");
    }

    private void processCommand(String command, String[] args) throws AppException {
        switch (command) {
            case "help":
            case "?":
                printHelp();
                break;
            case "exit":
            case "quit":
            case "q":
                running = false;
                break;
            case "clear":
                System.out.print("\033[H\033[2J");
                System.out.flush();
                break;
            case "dept":
            case "department":
                handleDepartment(args);
                break;
            case "user":
                handleUser(args);
                break;
            case "doc":
            case "document":
                handleDocument(args);
                break;
            case "req":
            case "request":
                handleRequest(args);
                break;
            case "eq":
            case "equipment":
                handleEquipment(args);
                break;
            case "notif":
            case "notification":
                handleNotification(args);
                break;
            case "stats":
                printStats();
                break;
            default:
                System.out.println("❓ Неизвестная команда: " + command);
                System.out.println("💡 Введите 'help' для списка команд");
        }
    }


    private void handleDepartment(String[] args) throws AppException {
        if (args.length == 0) { printDepartments(); return; }
        switch (args[0].toLowerCase()) {
            case "list":
                printDepartments();
                break;
            case "get":
                if (args.length < 2) { System.out.println("Использование: dept get <id>"); return; }
                Department d = departmentDao.getDepartmentById(Long.parseLong(args[1]));
                System.out.println("🏢 Отдел #" + d.getId() + ": " + d.getName());
                break;
            case "create":
                if (args.length < 2) { System.out.println("Использование: dept create <название>"); return; }
                Department newDept = new Department();
                newDept.setName(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
                departmentDao.addDepartment(newDept);
                departmentDao.saveToStorage();
                System.out.println("✅ Отдел создан с ID=" + newDept.getId());
                break;
            case "update":
            case "update-name":
                if (args.length < 3) { System.out.println("Использование: dept update-name <id> <новое название>"); return; }
                Department deptToUpdate = departmentDao.getDepartmentById(Long.parseLong(args[1]));
                deptToUpdate.setName(String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
                departmentDao.updateDepartment(deptToUpdate);
                departmentDao.saveToStorage();
                System.out.println("✅ Отдел #" + deptToUpdate.getId() + " обновлён");
                break;
            case "delete":
                if (args.length < 2) { System.out.println("Использование: dept delete <id>"); return; }
                departmentDao.deleteDepartment(Long.parseLong(args[1]));
                departmentDao.saveToStorage();
                System.out.println("✅ Отдел удалён");
                break;
            default:
                System.out.println("Неизвестная подкоманда. Доступно: list, get, create, update-name, delete");
        }
    }


    private void handleUser(String[] args) throws AppException {
        if (args.length == 0) { printUsers(); return; }
        switch (args[0].toLowerCase()) {
            case "list":
                printUsers();
                break;
            case "get":
                if (args.length < 2) { System.out.println("Использование: user get <id>"); return; }
                User u = userDao.getUserById(Long.parseLong(args[1]));
                printUser(u);
                break;
            case "create":
                if (args.length < 3) {
                    System.out.println("Использование: user create <login> <fullName> [email]");
                    return;
                }
                User newUser = new User();
                newUser.setLogin(args[1]);
                newUser.setFullName(String.join(" ", Arrays.copyOfRange(args, 2, args.length > 3 ? args.length - 1 : args.length)));
                newUser.setEmail(args.length > 3 ? args[args.length - 1] : args[1] + "@corp.ru");
                newUser.setRole(UserRole.EMPLOYEE);
                newUser.setStatus(UserStatus.ACTIVE);
                newUser.setCreatedAt(LocalDateTime.now());
                newUser.setUpdatedAt(LocalDateTime.now());
                userDao.addUser(newUser);
                userDao.saveToStorage();
                System.out.println("✅ Пользователь создан с ID=" + newUser.getId());
                break;
            case "update-name":
                if (args.length < 3) { System.out.println("Использование: user update-name <id> <новое ФИО>"); return; }
                User uName = userDao.getUserById(Long.parseLong(args[1]));
                uName.setFullName(String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
                uName.setUpdatedAt(LocalDateTime.now());
                userDao.updateUser(uName);
                userDao.saveToStorage();
                System.out.println("✅ ФИО пользователя #" + uName.getId() + " обновлено");
                break;
            case "update-email":
                if (args.length < 3) { System.out.println("Использование: user update-email <id> <новый email>"); return; }
                User uEmail = userDao.getUserById(Long.parseLong(args[1]));
                uEmail.setEmail(args[2]);
                uEmail.setUpdatedAt(LocalDateTime.now());
                userDao.updateUser(uEmail);
                userDao.saveToStorage();
                System.out.println("✅ Email пользователя #" + uEmail.getId() + " обновлён");
                break;
            case "update-role":
                if (args.length < 3) { System.out.println("Использование: user update-role <id> <EMPLOYEE|MANAGER|ADMIN>"); return; }
                User uRole = userDao.getUserById(Long.parseLong(args[1]));
                uRole.setRole(UserRole.valueOf(args[2].toUpperCase()));
                uRole.setUpdatedAt(LocalDateTime.now());
                userDao.updateUser(uRole);
                userDao.saveToStorage();
                System.out.println("✅ Роль пользователя #" + uRole.getId() + " обновлена");
                break;
            case "update-status":
                if (args.length < 3) { System.out.println("Использование: user update-status <id> <ACTIVE|INACTIVE|BLOCKED>"); return; }
                User uStatus = userDao.getUserById(Long.parseLong(args[1]));
                uStatus.setStatus(UserStatus.valueOf(args[2].toUpperCase()));
                uStatus.setUpdatedAt(LocalDateTime.now());
                userDao.updateUser(uStatus);
                userDao.saveToStorage();
                System.out.println("✅ Статус пользователя #" + uStatus.getId() + " обновлён");
                break;
            case "delete":
                if (args.length < 2) { System.out.println("Использование: user delete <id>"); return; }
                userDao.deleteUser(Long.parseLong(args[1]));
                userDao.saveToStorage();
                System.out.println("✅ Пользователь удалён");
                break;
            default:
                System.out.println("Неизвестная подкоманда. Доступно: list, get, create, update-name, update-email, update-role, update-status, delete");
        }
    }


    private void handleDocument(String[] args) throws AppException {
        if (args.length == 0) { printDocuments(); return; }
        switch (args[0].toLowerCase()) {
            case "list":
                printDocuments();
                break;
            case "get":
                if (args.length < 2) { System.out.println("Использование: doc get <id>"); return; }
                Document d = documentDao.getDocumentById(Long.parseLong(args[1]));
                printDocument(d);
                break;
            case "create":
                if (args.length < 3) {
                    System.out.println("Использование: doc create <title> <type> [ownerId]");
                    return;
                }
                Document newDoc = new Document();
                newDoc.setTitle(args[1]);
                newDoc.setType(args[2]);
                newDoc.setStatus(DocumentStatus.DRAFT);
                newDoc.setOwnerId(args.length > 3 ? Long.parseLong(args[3]) : 1L);
                newDoc.setCreatedById(newDoc.getOwnerId());
                newDoc.setCreatedAt(LocalDateTime.now());
                newDoc.setUpdatedAt(LocalDateTime.now());
                documentDao.addDocument(newDoc);
                documentDao.saveToStorage();
                System.out.println("✅ Документ создан с ID=" + newDoc.getId());
                break;
            case "update-title":
                if (args.length < 3) { System.out.println("Использование: doc update-title <id> <новый заголовок>"); return; }
                Document dTitle = documentDao.getDocumentById(Long.parseLong(args[1]));
                dTitle.setTitle(args[2]);
                dTitle.setUpdatedAt(LocalDateTime.now());
                documentDao.updateDocument(dTitle);
                documentDao.saveToStorage();
                System.out.println("✅ Заголовок документа #" + dTitle.getId() + " обновлён");
                break;
            case "update-status":
                if (args.length < 3) { System.out.println("Использование: doc update-status <id> <DRAFT|APPROVED|REJECTED|ARCHIVED>"); return; }
                Document dStatus = documentDao.getDocumentById(Long.parseLong(args[1]));
                dStatus.setStatus(DocumentStatus.valueOf(args[2].toUpperCase()));
                dStatus.setUpdatedAt(LocalDateTime.now());
                documentDao.updateDocument(dStatus);
                documentDao.saveToStorage();
                System.out.println("✅ Статус документа #" + dStatus.getId() + " обновлён");
                break;
            case "delete":
                if (args.length < 2) { System.out.println("Использование: doc delete <id>"); return; }
                documentDao.deleteDocument(Long.parseLong(args[1]));
                documentDao.saveToStorage();
                System.out.println("✅ Документ удалён");
                break;
            default:
                System.out.println("Неизвестная подкоманда. Доступно: list, get, create, update-title, update-status, delete");
        }
    }


    private void handleRequest(String[] args) throws AppException {
        if (args.length == 0) { printRequests(); return; }
        switch (args[0].toLowerCase()) {
            case "list":
                printRequests();
                break;
            case "get":
                if (args.length < 2) { System.out.println("Использование: req get <id>"); return; }
                Request r = requestDao.getRequestById(Long.parseLong(args[1]));
                printRequest(r);
                break;
            case "create":
                if (args.length < 3) {
                    System.out.println("Использование: req create <title> <type: VACATION|BUSINESS_TRIP|SICK_LEAVE>");
                    return;
                }
                Request newReq = new Request();
                newReq.setTitle(args[1]);
                newReq.setType(RequestType.valueOf(args[2].toUpperCase()));
                newReq.setStatus(RequestStatus.SUBMITTED);
                newReq.setAuthorId(1L);
                newReq.setStartDate(LocalDate.now().plusDays(7));
                newReq.setEndDate(LocalDate.now().plusDays(14));
                newReq.setCreatedAt(LocalDateTime.now());
                newReq.setUpdatedAt(LocalDateTime.now());
                requestDao.addRequest(newReq);
                requestDao.saveToStorage();
                System.out.println("✅ Заявка создана с ID=" + newReq.getId());
                break;
            case "update-status":
                if (args.length < 3) { System.out.println("Использование: req update-status <id> <SUBMITTED|APPROVED|REJECTED|CANCELLED>"); return; }
                Request rStatus = requestDao.getRequestById(Long.parseLong(args[1]));
                rStatus.setStatus(RequestStatus.valueOf(args[2].toUpperCase()));
                rStatus.setUpdatedAt(LocalDateTime.now());
                requestDao.updateRequest(rStatus);
                requestDao.saveToStorage();
                System.out.println("✅ Статус заявки #" + rStatus.getId() + " обновлён");
                break;
            case "delete":
                if (args.length < 2) { System.out.println("Использование: req delete <id>"); return; }
                requestDao.deleteRequest(Long.parseLong(args[1]));
                requestDao.saveToStorage();
                System.out.println("✅ Заявка удалена");
                break;
            default:
                System.out.println("Неизвестная подкоманда. Доступно: list, get, create, update-status, delete");
        }
    }


    private void handleEquipment(String[] args) throws AppException {
        if (args.length == 0) { printEquipment(); return; }
        switch (args[0].toLowerCase()) {
            case "list":
                printEquipment();
                break;
            case "get":
                if (args.length < 2) { System.out.println("Использование: eq get <id>"); return; }
                Equipment e = equipmentDao.getEquipmentById(Long.parseLong(args[1]));
                printEquipment(e);
                break;
            case "create":
                if (args.length < 3) {
                    System.out.println("Использование: eq create <inventoryNumber> <name> [type]");
                    return;
                }
                Equipment newEq = new Equipment();
                newEq.setInventoryNumber(args[1]);
                newEq.setName(args[2]);
                newEq.setType(args.length > 3 ? args[3] : "OTHER");
                newEq.setStatus(EquipmentStatus.AVAILABLE);
                newEq.setAssignedAt(LocalDateTime.now());
                newEq.setConfirmedAt(LocalDateTime.now());
                equipmentDao.addEquipment(newEq);
                equipmentDao.saveToStorage();
                System.out.println("✅ Оборудование создано с ID=" + newEq.getId());
                break;
            case "update-name":
                if (args.length < 3) { System.out.println("Использование: eq update-name <id> <новое название>"); return; }
                Equipment eName = equipmentDao.getEquipmentById(Long.parseLong(args[1]));
                eName.setName(String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
                equipmentDao.updateEquipment(eName);
                equipmentDao.saveToStorage();
                System.out.println("✅ Название оборудования #" + eName.getId() + " обновлено");
                break;
            case "update-status":
                if (args.length < 3) { System.out.println("Использование: eq update-status <id> <AVAILABLE|ASSIGNED|REPAIR|DECOMMISSIONED>"); return; }
                Equipment eStatus = equipmentDao.getEquipmentById(Long.parseLong(args[1]));
                eStatus.setStatus(EquipmentStatus.valueOf(args[2].toUpperCase()));
                equipmentDao.updateEquipment(eStatus);
                equipmentDao.saveToStorage();
                System.out.println("✅ Статус оборудования #" + eStatus.getId() + " обновлён");
                break;
            case "delete":
                if (args.length < 2) { System.out.println("Использование: eq delete <id>"); return; }
                equipmentDao.deleteEquipment(Long.parseLong(args[1]));
                equipmentDao.saveToStorage();
                System.out.println("✅ Оборудование удалено");
                break;
            default:
                System.out.println("Неизвестная подкоманда. Доступно: list, get, create, update-name, update-status, delete");
        }
    }


    private void handleNotification(String[] args) throws AppException {
        if (args.length == 0) { printNotifications(); return; }
        switch (args[0].toLowerCase()) {
            case "list":
                printNotifications();
                break;
            case "get":
                if (args.length < 2) { System.out.println("Использование: notif get <id>"); return; }
                Notification n = notificationDao.getNotificationById(Long.parseLong(args[1]));
                System.out.println("\n🔔 Уведомление #" + n.getId() + ":");
                System.out.println("  Получатель: " + n.getRecipientId());
                System.out.println("  Сообщение:  " + n.getMessage());
                System.out.println("  Прочитано:  " + (Boolean.TRUE.equals(n.getRead()) ? "✓ Да" : "✗ Нет"));
                System.out.println("  Создано:    " + (n.getCreatedAt() != null ? n.getCreatedAt().format(DATETIME_FMT) : "-"));
                break;
            case "create":
                if (args.length < 2) {
                    System.out.println("Использование: notif create <message>");
                    return;
                }
                Notification newN = new Notification();
                newN.setRecipientId(1L);
                newN.setMessage(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
                newN.setRead(false);
                newN.setCreatedAt(LocalDateTime.now());
                notificationDao.addNotification(newN);
                notificationDao.saveToStorage();
                System.out.println("✅ Уведомление создано с ID=" + newN.getId());
                break;
            case "mark-read":
            case "update-read":
                if (args.length < 2) { System.out.println("Использование: notif mark-read <id>"); return; }
                Notification nRead = notificationDao.getNotificationById(Long.parseLong(args[1]));
                nRead.setRead(true);
                notificationDao.updateNotification(nRead);
                notificationDao.saveToStorage();
                System.out.println("✅ Уведомление #" + nRead.getId() + " отмечено как прочитанное");
                break;
            case "delete":
                if (args.length < 2) { System.out.println("Использование: notif delete <id>"); return; }
                notificationDao.deleteNotification(Long.parseLong(args[1]));
                notificationDao.saveToStorage();
                System.out.println("✅ Уведомление удалено");
                break;
            default:
                System.out.println("Неизвестная подкоманда. Доступно: list, get, create, mark-read, delete");
        }
    }


    private void printDepartments() throws AppException {
        List<Department> list = departmentDao.getAllDepartments();
        System.out.println("\n📋 Отделы (всего: " + list.size() + "):");
        System.out.println("─".repeat(50));
        System.out.printf("%-5s | %-30s%n", "ID", "Название");
        System.out.println("─".repeat(50));
        for (Department d : list) {
            System.out.printf("%-5d | %-30s%n", d.getId(), d.getName());
        }
    }

    private void printUsers() throws AppException {
        List<User> list = userDao.getAllUsers();
        System.out.println("\n👥 Пользователи (всего: " + list.size() + "):");
        System.out.println("─".repeat(80));
        System.out.printf("%-5s | %-15s | %-25s | %-10s%n", "ID", "Login", "ФИО", "Роль");
        System.out.println("─".repeat(80));
        for (User u : list) {
            System.out.printf("%-5d | %-15s | %-25s | %-10s%n",
                    u.getId(), u.getLogin(),
                    truncate(u.getFullName(), 25),
                    u.getRole());
        }
    }

    private void printUser(User u) {
        System.out.println("\n👤 Пользователь #" + u.getId() + ":");
        System.out.println("  Логин:     " + u.getLogin());
        System.out.println("  ФИО:       " + u.getFullName());
        System.out.println("  Email:     " + u.getEmail());
        System.out.println("  Роль:      " + u.getRole());
        System.out.println("  Статус:    " + u.getStatus());
        System.out.println("  Должность: " + u.getPosition());
    }

    private void printDocuments() throws AppException {
        List<Document> list = documentDao.getAllDocuments();
        System.out.println("\n📄 Документы (всего: " + list.size() + "):");
        System.out.println("─".repeat(80));
        System.out.printf("%-5s | %-25s | %-10s | %-10s%n", "ID", "Заголовок", "Тип", "Статус");
        System.out.println("─".repeat(80));
        for (Document d : list) {
            System.out.printf("%-5d | %-25s | %-10s | %-10s%n",
                    d.getId(), truncate(d.getTitle(), 25), d.getType(), d.getStatus());
        }
    }

    private void printDocument(Document d) {
        System.out.println("\n📄 Документ #" + d.getId() + ":");
        System.out.println("  Заголовок: " + d.getTitle());
        System.out.println("  Тип:       " + d.getType());
        System.out.println("  Статус:    " + d.getStatus());
        System.out.println("  Владелец:  " + d.getOwnerId());
        System.out.println("  Файл:      " + d.getFileUrl());
        System.out.println("  Комментарий: " + d.getComment());
    }

    private void printRequests() throws AppException {
        List<Request> list = requestDao.getAllRequests();
        System.out.println("\n📨 Заявки (всего: " + list.size() + "):");
        System.out.println("─".repeat(80));
        System.out.printf("%-5s | %-25s | %-15s | %-10s%n", "ID", "Заголовок", "Тип", "Статус");
        System.out.println("─".repeat(80));
        for (Request r : list) {
            System.out.printf("%-5d | %-25s | %-15s | %-10s%n",
                    r.getId(), truncate(r.getTitle(), 25), r.getType(), r.getStatus());
        }
    }

    private void printRequest(Request r) {
        System.out.println("\n📨 Заявка #" + r.getId() + ":");
        System.out.println("  Заголовок:   " + r.getTitle());
        System.out.println("  Тип:         " + r.getType());
        System.out.println("  Статус:      " + r.getStatus());
        System.out.println("  Автор:       " + r.getAuthorId());
        System.out.println("  Описание:    " + r.getDescription());
        System.out.println("  Период:      " + r.getStartDate() + " — " + r.getEndDate());
    }

    private void printEquipment() throws AppException {
        List<Equipment> list = equipmentDao.getAllEquipment();
        System.out.println("\n💻 Оборудование (всего: " + list.size() + "):");
        System.out.println("─".repeat(80));
        System.out.printf("%-5s | %-12s | %-25s | %-10s | %-10s%n",
                "ID", "Инв.№", "Название", "Тип", "Статус");
        System.out.println("─".repeat(80));
        for (Equipment e : list) {
            System.out.printf("%-5d | %-12s | %-25s | %-10s | %-10s%n",
                    e.getId(), e.getInventoryNumber(),
                    truncate(e.getName(), 25), e.getType(), e.getStatus());
        }
    }

    private void printEquipment(Equipment e) {
        System.out.println("\n💻 Оборудование #" + e.getId() + ":");
        System.out.println("  Инв. номер: " + e.getInventoryNumber());
        System.out.println("  Название:   " + e.getName());
        System.out.println("  Тип:        " + e.getType());
        System.out.println("  Статус:     " + e.getStatus());
        System.out.println("  Выдано:     " + e.getAssignedToId());
    }

    private void printNotifications() throws AppException {
        List<Notification> list = notificationDao.getAllNotifications();
        System.out.println("\n🔔 Уведомления (всего: " + list.size() + "):");
        System.out.println("─".repeat(80));
        System.out.printf("%-5s | %-7s | %-50s | %-15s%n", "ID", "Прочит.", "Сообщение", "Дата");
        System.out.println("─".repeat(80));
        for (Notification n : list) {
            System.out.printf("%-5d | %-7s | %-50s | %-15s%n",
                    n.getId(),
                    Boolean.TRUE.equals(n.getRead()) ? "✓" : "✗",
                    truncate(n.getMessage(), 50),
                    n.getCreatedAt() != null ? n.getCreatedAt().format(DATETIME_FMT) : "-");
        }
    }

    private void printStats() throws AppException {
        System.out.println("\n📊 Статистика корпоративной системы:");
        System.out.println("─".repeat(40));
        System.out.printf("  🏢 Отделов:          %d%n", departmentDao.getAllDepartments().size());
        System.out.printf("  👥 Пользователей:    %d%n", userDao.getAllUsers().size());
        System.out.printf("  📄 Документов:       %d%n", documentDao.getAllDocuments().size());
        System.out.printf("  📨 Заявок:           %d%n", requestDao.getAllRequests().size());
        System.out.printf("  💻 Оборудования:     %d%n", equipmentDao.getAllEquipment().size());
        System.out.printf("  🔔 Уведомлений:      %d%n", notificationDao.getAllNotifications().size());
        System.out.println("─".repeat(40));
    }


    private void printWelcome() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║     КОРПОРАТИВНАЯ СИСТЕМА УПРАВЛЕНИЯ v1.0 (CLI)         ║");
        System.out.println("║                                                          ║");
        System.out.println("║  Разработчик: Артем Дзуба                                ║");
        System.out.println("║  Хранилища: JDBC (H2) + CSV + XML                        ║");
        System.out.println("║                                                          ║");
        System.out.println("║  Введите 'help' для списка команд                        ║");
        System.out.println("║  Введите 'exit' для выхода                               ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    private void printHelp() {
        System.out.println("\n📖 Доступные команды:");
        System.out.println("─".repeat(70));
        System.out.println("  ОБОБЩЁННЫЕ:");
        System.out.println("    help, ?              - Показать эту справку");
        System.out.println("    stats                - Статистика по всем сущностям");
        System.out.println("    clear                - Очистить экран");
        System.out.println("    exit, quit, q        - Выйти из программы");
        System.out.println();
        System.out.println("  ОТДЕЛЫ (dept):");
        System.out.println("    dept                         - Список всех отделов");
        System.out.println("    dept get <id>                - Показать отдел по ID");
        System.out.println("    dept create <name>           - Создать новый отдел");
        System.out.println("    dept update-name <id> <name> - Обновить название");
        System.out.println("    dept delete <id>             - Удалить отдел");
        System.out.println();
        System.out.println("  ПОЛЬЗОВАТЕЛИ (user):");
        System.out.println("    user                              - Список всех пользователей");
        System.out.println("    user get <id>                     - Показать пользователя по ID");
        System.out.println("    user create <login> <ФИО> [email] - Создать пользователя");
        System.out.println("    user update-name <id> <ФИО>       - Обновить ФИО");
        System.out.println("    user update-email <id> <email>    - Обновить email");
        System.out.println("    user update-role <id> <ROLE>      - Обновить роль (EMPLOYEE/MANAGER/ADMIN)");
        System.out.println("    user update-status <id> <STATUS>  - Обновить статус (ACTIVE/INACTIVE/BLOCKED)");
        System.out.println("    user delete <id>                  - Удалить пользователя");
        System.out.println();
        System.out.println("  ДОКУМЕНТЫ (doc):");
        System.out.println("    doc                               - Список всех документов");
        System.out.println("    doc get <id>                      - Показать документ по ID");
        System.out.println("    doc create <title> <type> [owner] - Создать документ");
        System.out.println("    doc update-title <id> <title>     - Обновить заголовок");
        System.out.println("    doc update-status <id> <STATUS>   - Обновить статус (DRAFT/APPROVED/REJECTED/ARCHIVED)");
        System.out.println("    doc delete <id>                   - Удалить документ");
        System.out.println();
        System.out.println("  ЗАЯВКИ (req):");
        System.out.println("    req                               - Список всех заявок");
        System.out.println("    req get <id>                      - Показать заявку по ID");
        System.out.println("    req create <title> <type>         - Создать заявку (VACATION/BUSINESS_TRIP/SICK_LEAVE)");
        System.out.println("    req update-status <id> <STATUS>   - Обновить статус (SUBMITTED/APPROVED/REJECTED/CANCELLED)");
        System.out.println("    req delete <id>                   - Удалить заявку");
        System.out.println();
        System.out.println("  ОБОРУДОВАНИЕ (eq):");
        System.out.println("    eq                                - Список всего оборудования");
        System.out.println("    eq get <id>                       - Показать оборудование по ID");
        System.out.println("    eq create <inv№> <name> [type]    - Создать оборудование");
        System.out.println("    eq update-name <id> <name>        - Обновить название");
        System.out.println("    eq update-status <id> <STATUS>    - Обновить статус (AVAILABLE/ASSIGNED/REPAIR/DECOMMISSIONED)");
        System.out.println("    eq delete <id>                    - Удалить оборудование");
        System.out.println();
        System.out.println("  УВЕДОМЛЕНИЯ (notif):");
        System.out.println("    notif                             - Список всех уведомлений");
        System.out.println("    notif get <id>                    - Показать уведомление по ID");
        System.out.println("    notif create <message>            - Создать уведомление");
        System.out.println("    notif mark-read <id>              - Отметить как прочитанное");
        System.out.println("    notif delete <id>                 - Удалить уведомление");
        System.out.println("─".repeat(70));
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "-";
        return s.length() > maxLen ? s.substring(0, maxLen - 2) + ".." : s;
    }
}