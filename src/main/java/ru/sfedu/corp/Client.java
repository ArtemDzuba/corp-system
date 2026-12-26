package ru.sfedu.corp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.*;
import ru.sfedu.corp.cli.CliApplication;
import ru.sfedu.corp.dao.*;
import ru.sfedu.corp.exception.AppException;
import ru.sfedu.corp.service.DocumentService;
import ru.sfedu.corp.service.RequestService;
import ru.sfedu.corp.service.UserService;

import java.io.InputStream;
import java.time.LocalDate;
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
        log.info("=== Запуск корпоративной системы (накопительный режим) ===");

        Properties config = loadConfig();

        log.info("--- 0. Инициализация подключения к реляционной БД (JDBC) ---");
        DatabaseConnection dbConnection = new DatabaseConnection(config);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(dbConnection);
        try {
            dbInitializer.initialize();
        } catch (AppException e) {
            log.error("⚠️ Ошибка инициализации БД: " + e.getMessage());
        }

        try (HistoryRepository historyRepo = new HistoryRepository()) {

            // ==========================================
            // 1. DEPARTMENT
            // ==========================================
            log.info("--- 1. Department ---");
            DepartmentDao departmentDao = new DepartmentDao();
            DepartmentDaoJdbc deptJdbcDao = new DepartmentDaoJdbc(dbConnection);
            JdbcDataProvider<Department> deptJdbcProvider = new JdbcDataProvider<>(deptJdbcDao, "department");
            CsvDataProvider<Department> deptCsvProvider = new CsvDataProvider<>("data/departments.csv", Department.class, "name");
            XmlDataProvider<Department> deptXmlProvider = new XmlDataProvider<>("data/departments.xml", Department.class);
            CompositeDataProvider<Department> deptCompositeProvider = new CompositeDataProvider<>(
                    deptJdbcProvider, deptCsvProvider, deptXmlProvider);
            departmentDao.setDataProvider(deptCompositeProvider);

            // 🔥 Загружаем существующие записи
            try { departmentDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }
            log.info("Загружено отделов: " + departmentDao.getAllDepartments().size());

            Department dept = new Department();
            dept.setName("IT Отдел_" + System.currentTimeMillis());
            departmentDao.addDepartment(dept);
            departmentDao.saveToStorage();
            Long realDeptId = dept.getId();
            log.info("✅ Department создан с ID=" + realDeptId + ". Всего: " + departmentDao.getAllDepartments().size());

            // ==========================================
            // 2. USER
            // ==========================================
            log.info("--- 2. User ---");
            UserDao userDao = new UserDao();
            UserDaoJdbc userDaoJdbc = new UserDaoJdbc(dbConnection);
            UserService userService = new UserService(userDao, historyRepo);

            CsvDataProvider<User> userCsvProvider = new CsvDataProvider<>(
                    "data/users.csv", User.class,
                    "login", "passwordHash", "fullName", "email", "phone", "birthDate",
                    "position", "role", "status", "departmentId", "createdAt", "updatedAt");
            XmlDataProvider<User> userXmlProvider = new XmlDataProvider<>("data/users.xml", User.class);
            JdbcDataProvider<User> userJdbcProvider = new JdbcDataProvider<>(userDaoJdbc, "user_entity");
            CompositeDataProvider<User> userCompositeProvider = new CompositeDataProvider<>(
                    userJdbcProvider, userCsvProvider, userXmlProvider);
            userDao.setDataProvider(userCompositeProvider);

            try { userDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }
            log.info("Загружено пользователей: " + userDao.getAllUsers().size());

            User user1 = new User();
            user1.setLogin("ivanov_ii_" + System.currentTimeMillis());
            user1.setPasswordHash("hash_" + System.currentTimeMillis());
            user1.setFullName("Иванов Иван Иванович");
            user1.setEmail("ivanov_" + System.currentTimeMillis() + "@test.com");
            user1.setPhone("+79991234567");
            user1.setBirthDate(LocalDate.of(1990, 1, 15));
            user1.setPosition("Senior Developer");
            user1.setRole(UserRole.EMPLOYEE);
            user1.setStatus(UserStatus.ACTIVE);
            user1.setDepartmentId(realDeptId);
            user1.setCreatedAt(LocalDateTime.now());
            user1.setUpdatedAt(LocalDateTime.now());

            userService.registerUser(user1);
            userDao.saveToStorage();
            Long realUserId = user1.getId();
            log.info("✅ User создан с ID=" + realUserId + ". Всего: " + userDao.getAllUsers().size());

            // ==========================================
            // 3. DOCUMENT
            // ==========================================
            log.info("--- 3. Document ---");
            DocumentDao documentDao = new DocumentDao();
            DocumentDaoJdbc documentDaoJdbc = new DocumentDaoJdbc(dbConnection);
            DocumentService documentService = new DocumentService(documentDao, historyRepo);

            CsvDataProvider<Document> docCsvProvider = new CsvDataProvider<>(
                    "data/documents.csv", Document.class,
                    "title", "type", "status", "template", "archived", "fileUrl",
                    "ownerId", "createdById", "comment", "signature", "signedAt", "createdAt", "updatedAt");
            XmlDataProvider<Document> docXmlProvider = new XmlDataProvider<>("data/documents.xml", Document.class);
            JdbcDataProvider<Document> docJdbcProvider = new JdbcDataProvider<>(documentDaoJdbc, "document");
            CompositeDataProvider<Document> docCompositeProvider = new CompositeDataProvider<>(
                    docJdbcProvider, docCsvProvider, docXmlProvider);
            documentDao.setDataProvider(docCompositeProvider);

            try { documentDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }
            log.info("Загружено документов: " + documentDao.getAllDocuments().size());

            Document doc = new Document();
            doc.setTitle("Приказ_" + System.currentTimeMillis());
            doc.setType("ORDER");
            doc.setStatus(DocumentStatus.DRAFT);
            doc.setTemplate(false);
            doc.setArchived(false);
            doc.setFileUrl("/docs/order_" + System.currentTimeMillis() + ".pdf");
            doc.setOwnerId(realUserId);
            doc.setCreatedById(realUserId);
            doc.setComment("Документ создан " + LocalDateTime.now());
            doc.setCreatedAt(LocalDateTime.now());
            doc.setUpdatedAt(LocalDateTime.now());

            documentService.createDocument(doc, realUserId);
            documentDao.saveToStorage();
            Long realDocId = doc.getId();
            log.info("✅ Document создан с ID=" + realDocId + ". Всего: " + documentDao.getAllDocuments().size());

            // ==========================================
            // 4. REQUEST
            // ==========================================
            log.info("--- 4. Request ---");
            RequestDao requestDao = new RequestDao();
            RequestDaoJdbc requestDaoJdbc = new RequestDaoJdbc(dbConnection);
            RequestService requestService = new RequestService(requestDao, historyRepo);

            CsvDataProvider<Request> reqCsvProvider = new CsvDataProvider<>(
                    "data/requests.csv", Request.class,
                    "title", "type", "status", "description", "authorId", "startDate", "endDate", "createdAt", "updatedAt");
            XmlDataProvider<Request> reqXmlProvider = new XmlDataProvider<>("data/requests.xml", Request.class);
            JdbcDataProvider<Request> reqJdbcProvider = new JdbcDataProvider<>(requestDaoJdbc, "request");
            CompositeDataProvider<Request> reqCompositeProvider = new CompositeDataProvider<>(
                    reqJdbcProvider, reqCsvProvider, reqXmlProvider);
            requestDao.setDataProvider(reqCompositeProvider);

            try { requestDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }
            log.info("Загружено заявок: " + requestDao.getAllRequests().size());

            Request req = new Request();
            req.setType(RequestType.VACATION);
            req.setStatus(RequestStatus.SUBMITTED);
            req.setTitle("Заявление_" + System.currentTimeMillis());
            req.setDescription("Заявка создана " + LocalDateTime.now());
            req.setAuthorId(realUserId);
            req.setStartDate(LocalDate.now().plusDays(14));
            req.setEndDate(LocalDate.now().plusDays(28));
            req.setCreatedAt(LocalDateTime.now());
            req.setUpdatedAt(LocalDateTime.now());

            requestService.submitRequest(req, realUserId);
            requestDao.saveToStorage();
            Long realReqId = req.getId();
            log.info("✅ Request создан с ID=" + realReqId + ". Всего: " + requestDao.getAllRequests().size());

            // ==========================================
            // 5. EQUIPMENT
            // ==========================================
            log.info("--- 5. Equipment ---");
            EquipmentDao equipmentDao = new EquipmentDao();
            EquipmentDaoJdbc eqJdbcDao = new EquipmentDaoJdbc(dbConnection);
            CsvDataProvider<Equipment> eqCsvProvider = new CsvDataProvider<>(
                    "data/equipment.csv", Equipment.class,
                    "inventoryNumber", "name", "type", "status", "assignedAt", "confirmedAt", "assignedToId");
            XmlDataProvider<Equipment> eqXmlProvider = new XmlDataProvider<>("data/equipment.xml", Equipment.class);
            JdbcDataProvider<Equipment> eqJdbcProvider = new JdbcDataProvider<>(eqJdbcDao, "equipment");
            CompositeDataProvider<Equipment> eqCompositeProvider = new CompositeDataProvider<>(
                    eqJdbcProvider, eqCsvProvider, eqXmlProvider);
            equipmentDao.setDataProvider(eqCompositeProvider);

            try { equipmentDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }
            log.info("Загружено оборудования: " + equipmentDao.getAllEquipment().size());

            Equipment eq = new Equipment();
            eq.setInventoryNumber("INV-" + System.currentTimeMillis());
            eq.setName("Ноутбук Dell Latitude 5420");
            eq.setType("LAPTOP");
            eq.setStatus(EquipmentStatus.AVAILABLE);
            eq.setAssignedAt(LocalDateTime.now());
            eq.setConfirmedAt(LocalDateTime.now());
            eq.setAssignedToId(realUserId);
            equipmentDao.addEquipment(eq);
            equipmentDao.saveToStorage();
            Long realEqId = eq.getId();
            log.info("✅ Equipment создан с ID=" + realEqId + ". Всего: " + equipmentDao.getAllEquipment().size());

            // ==========================================
            // 6. DOCUMENT_APPROVAL
            // ==========================================
            log.info("--- 6. DocumentApproval ---");
            DocumentApprovalDao approvalDao = new DocumentApprovalDao();
            DocumentApprovalDaoJdbc approvalJdbcDao = new DocumentApprovalDaoJdbc(dbConnection);
            CsvDataProvider<DocumentApproval> approvalCsvProvider = new CsvDataProvider<>(
                    "data/document_approvals.csv", DocumentApproval.class,
                    "documentId", "approverId", "orderIndex", "status", "comment", "decidedAt");
            XmlDataProvider<DocumentApproval> approvalXmlProvider = new XmlDataProvider<>("data/document_approvals.xml", DocumentApproval.class);
            JdbcDataProvider<DocumentApproval> approvalJdbcProvider = new JdbcDataProvider<>(approvalJdbcDao, "document_approval");
            CompositeDataProvider<DocumentApproval> approvalCompositeProvider = new CompositeDataProvider<>(
                    approvalJdbcProvider, approvalCsvProvider, approvalXmlProvider);
            approvalDao.setDataProvider(approvalCompositeProvider);

            try { approvalDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }

            DocumentApproval approval = new DocumentApproval();
            approval.setDocumentId(realDocId);
            approval.setApproverId(realUserId);
            approval.setOrderIndex(1L);
            approval.setStatus(ApprovalStatus.PENDING);
            approval.setComment("Ожидает согласования " + System.currentTimeMillis());
            approval.setDecidedAt(LocalDateTime.now());
            approvalDao.addDocumentApproval(approval);
            approvalDao.saveToStorage();
            log.info("✅ DocumentApproval создан. Всего: " + approvalDao.getAllDocumentApprovals().size());

            // ==========================================
            // 7. REQUEST_COMMENT
            // ==========================================
            log.info("--- 7. RequestComment ---");
            RequestCommentDao commentDao = new RequestCommentDao();
            RequestCommentDaoJdbc commentJdbcDao = new RequestCommentDaoJdbc(dbConnection);
            CsvDataProvider<RequestComment> commentCsvProvider = new CsvDataProvider<>(
                    "data/request_comments.csv", RequestComment.class,
                    "requestId", "authorId", "text", "createdAt");
            XmlDataProvider<RequestComment> commentXmlProvider = new XmlDataProvider<>("data/request_comments.xml", RequestComment.class);
            JdbcDataProvider<RequestComment> commentJdbcProvider = new JdbcDataProvider<>(commentJdbcDao, "request_comment");
            CompositeDataProvider<RequestComment> commentCompositeProvider = new CompositeDataProvider<>(
                    commentJdbcProvider, commentCsvProvider, commentXmlProvider);
            commentDao.setDataProvider(commentCompositeProvider);

            try { commentDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }

            RequestComment comment = new RequestComment();
            comment.setRequestId(realReqId);
            comment.setAuthorId(realUserId);
            comment.setText("Комментарий " + System.currentTimeMillis());
            comment.setCreatedAt(LocalDateTime.now());
            commentDao.addRequestComment(comment);
            commentDao.saveToStorage();
            log.info("✅ RequestComment создан. Всего: " + commentDao.getAllRequestComments().size());

            // ==========================================
            // 8. NOTIFICATION
            // ==========================================
            log.info("--- 8. Notification ---");
            NotificationDao notificationDao = new NotificationDao();
            NotificationDaoJdbc notifJdbcDao = new NotificationDaoJdbc(dbConnection);
            CsvDataProvider<Notification> notifCsvProvider = new CsvDataProvider<>(
                    "data/notifications.csv", Notification.class,
                    "recipientId", "message", "read", "createdAt");
            XmlDataProvider<Notification> notifXmlProvider = new XmlDataProvider<>("data/notifications.xml", Notification.class);
            JdbcDataProvider<Notification> notifJdbcProvider = new JdbcDataProvider<>(notifJdbcDao, "notification");
            CompositeDataProvider<Notification> notifCompositeProvider = new CompositeDataProvider<>(
                    notifJdbcProvider, notifCsvProvider, notifXmlProvider);
            notificationDao.setDataProvider(notifCompositeProvider);

            try { notificationDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }

            Notification notif = new Notification();
            notif.setRecipientId(realUserId);
            notif.setMessage("Уведомление " + System.currentTimeMillis());
            notif.setRead(false);
            notif.setCreatedAt(LocalDateTime.now());
            notificationDao.addNotification(notif);
            notificationDao.saveToStorage();
            log.info("✅ Notification создан. Всего: " + notificationDao.getAllNotifications().size());

            // ==========================================
            // 9. EQUIPMENT_REQUEST
            // ==========================================
            log.info("--- 9. EquipmentRequest ---");
            EquipmentRequestDao eqReqDao = new EquipmentRequestDao();
            EquipmentRequestDaoJdbc eqReqJdbcDao = new EquipmentRequestDaoJdbc(dbConnection);
            CsvDataProvider<EquipmentRequest> eqReqCsvProvider = new CsvDataProvider<>(
                    "data/equipment_requests.csv", EquipmentRequest.class,
                    "kind", "description", "status", "equipmentId", "authorId", "createdAt");
            XmlDataProvider<EquipmentRequest> eqReqXmlProvider = new XmlDataProvider<>("data/equipment_requests.xml", EquipmentRequest.class);
            JdbcDataProvider<EquipmentRequest> eqReqJdbcProvider = new JdbcDataProvider<>(eqReqJdbcDao, "equipment_request");
            CompositeDataProvider<EquipmentRequest> eqReqCompositeProvider = new CompositeDataProvider<>(
                    eqReqJdbcProvider, eqReqCsvProvider, eqReqXmlProvider);
            eqReqDao.setDataProvider(eqReqCompositeProvider);

            try { eqReqDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }

            EquipmentRequest eqReq = new EquipmentRequest();
            eqReq.setEquipmentId(realEqId);
            eqReq.setAuthorId(realUserId);
            eqReq.setKind(EquipmentRequestKind.REPLACEMENT);
            eqReq.setStatus(EquipmentRequestStatus.NEW);
            eqReq.setDescription("Заявка " + System.currentTimeMillis());
            eqReq.setCreatedAt(LocalDateTime.now());
            eqReqDao.addEquipmentRequest(eqReq);
            eqReqDao.saveToStorage();
            log.info("✅ EquipmentRequest создан. Всего: " + eqReqDao.getAllEquipmentRequests().size());

            // ==========================================
            // 10. TRAINING_COURSE
            // ==========================================
            log.info("--- 10. TrainingCourse ---");
            TrainingCourseDao courseDao = new TrainingCourseDao();
            TrainingCourseDaoJdbc courseJdbcDao = new TrainingCourseDaoJdbc(dbConnection);
            CsvDataProvider<TrainingCourse> courseCsvProvider = new CsvDataProvider<>(
                    "data/training_courses.csv", TrainingCourse.class,
                    "title", "description", "provider", "startDate", "endDate", "status");
            XmlDataProvider<TrainingCourse> courseXmlProvider = new XmlDataProvider<>("data/training_courses.xml", TrainingCourse.class);
            JdbcDataProvider<TrainingCourse> courseJdbcProvider = new JdbcDataProvider<>(courseJdbcDao, "training_course");
            CompositeDataProvider<TrainingCourse> courseCompositeProvider = new CompositeDataProvider<>(
                    courseJdbcProvider, courseCsvProvider, courseXmlProvider);
            courseDao.setDataProvider(courseCompositeProvider);

            try { courseDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }

            TrainingCourse course = new TrainingCourse();
            course.setTitle("Java курс_" + System.currentTimeMillis());
            course.setDescription("Основы Java SE, ООП, коллекции");
            course.setProvider("IT Academy");
            course.setStartDate(LocalDate.now().plusDays(7));
            course.setEndDate(LocalDate.now().plusDays(30));
            course.setStatus(TrainingStatus.PUBLISHED);
            courseDao.addTrainingCourse(course);
            courseDao.saveToStorage();
            Long realCourseId = course.getId();
            log.info("✅ TrainingCourse создан с ID=" + realCourseId + ". Всего: " + courseDao.getAllTrainingCourses().size());

            // ==========================================
            // 11. TRAINING_ENROLLMENT
            // ==========================================
            log.info("--- 11. TrainingEnrollment ---");
            TrainingEnrollmentDao enrollmentDao = new TrainingEnrollmentDao();
            TrainingEnrollmentDaoJdbc enrollmentJdbcDao = new TrainingEnrollmentDaoJdbc(dbConnection);
            CsvDataProvider<TrainingEnrollment> enrollmentCsvProvider = new CsvDataProvider<>(
                    "data/training_enrollments.csv", TrainingEnrollment.class,
                    "userId", "courseId", "status", "enrolledAt");
            XmlDataProvider<TrainingEnrollment> enrollmentXmlProvider = new XmlDataProvider<>("data/training_enrollments.xml", TrainingEnrollment.class);
            JdbcDataProvider<TrainingEnrollment> enrollmentJdbcProvider = new JdbcDataProvider<>(enrollmentJdbcDao, "training_enrollment");
            CompositeDataProvider<TrainingEnrollment> enrollmentCompositeProvider = new CompositeDataProvider<>(
                    enrollmentJdbcProvider, enrollmentCsvProvider, enrollmentXmlProvider);
            enrollmentDao.setDataProvider(enrollmentCompositeProvider);

            try { enrollmentDao.loadFromStorage(); } catch (Exception e) { /* первый запуск */ }

            TrainingEnrollment enrollment = new TrainingEnrollment();
            enrollment.setUserId(realUserId);
            enrollment.setCourseId(realCourseId);
            enrollment.setStatus(EnrollmentStatus.ENROLLED);
            enrollment.setEnrolledAt(LocalDateTime.now());
            enrollmentDao.addTrainingEnrollment(enrollment);
            enrollmentDao.saveToStorage();
            log.info("✅ TrainingEnrollment создан. Всего: " + enrollmentDao.getAllTrainingEnrollments().size());

            log.info("=== Корпоративная система успешно выполнила сценарий ===");
            log.info("💡 Запустите программу ещё раз — записи накопятся!");

        } catch (AppException e) {
            log.error("Критическая ошибка: " + e.getMessage());
        } catch (Exception e) {
            log.error("Непредвиденная ошибка: " + e.getMessage());
            log.error("Стек ошибки:", e);
        }
    }

    public static void main(String[] args) {
        try {
            // Если передан аргумент "cli" — запускаем интерактивный режим
            if (args.length > 0 && "cli".equalsIgnoreCase(args[0])) {
                CliApplication cli = new CliApplication();
                cli.run();
            } else {
                // Иначе — старый режим создания демо-данных
                Client client = new Client();
                client.logBasicSystemInfo();
                client.runApplication();
            }
        } catch (Exception e) {
            System.err.println("❌ Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}