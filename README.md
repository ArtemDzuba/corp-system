Корпоративная информационная система (CorpSystem)

## Описание
Проект представляет собой корпоративную систему для управления сотрудниками, документами, запросами и оборудованием.

### Диаграмма вариантов использования (Use Case)

```plantuml
@startuml
    title Диаграмма вариантов использования корпоративной информационной системы
    
    skinparam shadowing false
    skinparam packageStyle rectangle
    skinparam nodesep 22
    skinparam ranksep 45
    skinparam defaultFontSize 12
    skinparam ArrowColor #A80036
    skinparam usecase {
      BackgroundColor #FEFECE
      BorderColor #A80036
    }
    skinparam rectangle {
      BorderColor #333333
      BackgroundColor #FFFFFF
    }
    
    actor "Пользователь" as User
    actor "Система" as System
    
    rectangle "Корпоративная информационная система" {
    
      usecase "Пользователи и оргструктура" as OD0
      usecase "Управление\nпользователями" as OD1
      usecase "Управление\nотделами" as OD2
      usecase "Мой профиль" as OD9
      usecase "Просмотр\nперсонала" as OD11
      usecase "Создать\nпользователя" as OD3
      usecase "Редактировать\nпользователя" as OD4
      usecase "Удалить\nпользователя" as OD5
      usecase "Создать\nотдел" as OD6
      usecase "Редактировать\nотдел" as OD7
      usecase "Удалить\nотдел" as OD8
      usecase "Мой профиль:\nредактирование" as OD10
    
      usecase "Обучение" as OBUCH1
      usecase "Запись на\nобучение" as OBUCH2
      usecase "Прохождение\nобучения" as OBUCH3
      usecase "Результаты\nобучений" as OBUCH4
      usecase "Тестирование\nпо обучению" as OBUCH5
      usecase "Получение\nсертификата" as OBUCH6
    
      usecase "Документы" as DOC1
      usecase "Работа и согласование\nдокументов" as DOC2
      usecase "Создание и загрузка\nдокументов" as DOC3
      usecase "Просмотр и поиск\nдокументов" as DOC4
      usecase "Отправка на\nсогласование" as DOC5
      usecase "Просмотр истории\nсогласований" as DOC6
      usecase "Шаблоны\nдокументов" as DOC7
      usecase "Версионирование\nдокументов" as DOC8
      usecase "Электронная\nподпись" as DOC9
      usecase "Архив\nдокументов" as DOC10
    
      usecase "Запросы и заявления" as ZAP1
      usecase "Создать запрос\nили заявление" as ZAP2
      usecase "Редактировать или удалить\nзапрос или заявление" as ZAP3
      usecase "Посмотреть статус\nзапроса или заявления" as ZAP4
      usecase "Ответить на запрос\nили заявление" as ZAP5
      usecase "Запрос на\nоборудование" as ZAP6
      usecase "Заявление на\nотпуск" as ZAP7
      usecase "Заявление на\nкомандировку" as ZAP8
      usecase "Заявление на\nбольничный" as ZAP9
      usecase "Запрос\nсправки" as ZAP10
      usecase "Заявление на\nматериальную помощь" as ZAP11
      usecase "Отправка уведомления\nо состоянии" as SendNotification
      usecase "Добавление\nкомментария" as AddComment
    
      usecase "Оборудование" as UC7
      usecase "Подтвердить свое\nоборудование" as UC20
      usecase "Заявка на\nремонт оборудования" as UC21
      usecase "Заявка на\nзамену оборудования" as UC22
    
      OD0 ..> OD1 : <<include>>
      OD0 ..> OD2 : <<include>>
      OD0 ..> OD9 : <<include>>
      OD0 ..> OD11 : <<include>>
      OD1 ..> OD3 : <<include>>
      OD1 ..> OD4 : <<include>>
      OD1 ..> OD5 : <<include>>
      OD2 ..> OD6 : <<include>>
      OD2 ..> OD7 : <<include>>
      OD2 ..> OD8 : <<include>>
      OD9 <.. OD10 : <<extend>>
    
      OBUCH1 ..> OBUCH2 : <<include>>
      OBUCH1 ..> OBUCH3 : <<include>>
      OBUCH1 ..> OBUCH4 : <<include>>
      OBUCH3 <.. OBUCH5 : <<extend>>
      OBUCH3 <.. OBUCH6 : <<extend>>
    
      DOC1 ..> DOC2 : <<include>>
      DOC1 ..> DOC3 : <<include>>
      DOC1 ..> DOC4 : <<include>>
      DOC1 ..> DOC5 : <<include>>
      DOC1 ..> DOC6 : <<include>>
      DOC1 ..> DOC7 : <<include>>
      DOC1 ..> DOC8 : <<include>>
      DOC1 ..> DOC9 : <<include>>
      DOC1 ..> DOC10 : <<include>>
    
      ZAP1 ..> ZAP2 : <<include>>
      ZAP1 ..> ZAP3 : <<include>>
      ZAP1 ..> ZAP4 : <<include>>
      ZAP1 ..> ZAP5 : <<include>>
      ZAP2 <.. ZAP6 : <<extend>>
      ZAP2 <.. ZAP7 : <<extend>>
      ZAP2 <.. ZAP8 : <<extend>>
      ZAP2 <.. ZAP9 : <<extend>>
      ZAP2 <.. ZAP10 : <<extend>>
      ZAP2 <.. ZAP11 : <<extend>>
      ZAP7 <.. SendNotification : <<extend>>
      ZAP7 <.. AddComment : <<extend>>
    
      UC7 <.. UC20 : <<extend>>
      UC7 <.. UC21 : <<extend>>
      UC7 <.. UC22 : <<extend>>
    
      OD10     -[hidden]-> OBUCH1
      OBUCH6   -[hidden]-> DOC1
      DOC10    -[hidden]-> ZAP1
      AddComment -[hidden]-> UC7
    }
    
    User -left-> OD0
    User --> OBUCH1
    User --> DOC1
    User --> ZAP1
    User --> UC7
    
    System -right-> OD0
    System --> OBUCH1
    System --> DOC1
    System --> ZAP1
    System --> UC7

@enduml
```



### Диаграмма классов (Class Diagram)

```plantuml
@startuml
title Диаграмма классов (POJO) корпоративной информационной системы

skinparam classAttributeIconSize 0
skinparam shadowing false
skinparam defaultFontSize 12
hide circle

' ================ Пользователи и оргструктура ================

package "Пользователи и оргструктура" {

    enum UserRole {
        EMPLOYEE
        HR
        MANAGER
        ADMIN
    }

    enum UserStatus {
        ACTIVE
        BLOCKED
        DISMISSED
    }

    User ..> UserRole : role
    User ..> UserStatus : status

    class User {
        ' --- авторизация ---
        - String login
        - String passwordHash
        ' --- персональные данные ---
        - String fullName
        - String email
        - String phone
        - LocalDate birthDate
        - String avatarUrl
        - String about
        ' --- оргструктура и доступ ---
        - String position
        - UserRole role
        - UserStatus status
        ' --- аудит ---
        - LocalDateTime createdAt
        - LocalDateTime updatedAt
    }

    class Department {
        - Long id
        - String name
    }
}

Department "1" -- "0..*" User : works in

' ================ Обучение ================

package "Обучение" {

    enum TrainingStatus {
        DRAFT
        PUBLISHED
        ARCHIVED
    }

    enum EnrollmentStatus {
        ENROLLED
        IN_PROGRESS
        PASSED
        RETRY
        CANCELLED
    }

    TrainingCourse ..> TrainingStatus : status
    TrainingEnrollment ..> EnrollmentStatus : status

    class TrainingCourse {
        - Long id
        - String title
        - String description
        - String provider
        - LocalDate startDate
        - LocalDate endDate
        - TrainingStatus status
    }

    class TrainingEnrollment {
        - Long id
        - EnrollmentStatus status
        - LocalDateTime enrolledAt
        - LocalDateTime completedAt
        - String certificateNumber
        - LocalDateTime certificateIssuedAt
    }
}

User "1" -- "0..*" TrainingEnrollment : enrolled
TrainingCourse "1" -- "0..*" TrainingEnrollment : for course

' ================ Документы ================

package "Документы" {

    enum DocumentStatus {
        DRAFT
        ON_APPROVAL
        APPROVED
        REJECTED
        ARCHIVED
    }

    enum ApprovalStatus {
        PENDING
        APPROVED
        REJECTED
        SKIPPED
    }

    Document ..> DocumentStatus : status
    DocumentApproval ..> ApprovalStatus : status

    class Document {
        - Long id
        - String title
        - String type
        - DocumentStatus status
        - Boolean template
        - Boolean archived
        - String fileUrl
        - String comment
        - String signature
        - LocalDateTime signedAt
        - LocalDateTime createdAt
        - LocalDateTime updatedAt
    }

    class DocumentApproval {
        - Long id
        - Integer orderIndex
        - ApprovalStatus status
        - String comment
        - LocalDateTime decidedAt
    }
}

User "1" -- "0..*" Document : owner
User "1" -- "0..*" Document : createdBy
Document "1" *-- "0..*" DocumentApproval : has step
User "1" -- "0..*" DocumentApproval : approver

' ================ Запросы и заявления ================

package "Запросы и заявления" {

    enum RequestType {
        EQUIPMENT
        VACATION
        BUSINESS_TRIP
        SICK_LEAVE
        CERTIFICATE
        FINANCIAL_AID
    }

    enum RequestStatus {
        DRAFT
        SUBMITTED
        IN_REVIEW
        NEEDS_INFO
        APPROVED
        REJECTED
        CANCELLED
        CLOSED
    }

    class Request {
        - Long id
        - RequestType type
        - RequestStatus status
        - String title
        - String description
        - LocalDate startDate
        - LocalDate endDate
        - BigDecimal amount
        - String destination
        - String equipmentType
        - String medicalDocumentUrl
        - LocalDateTime createdAt
        - LocalDateTime updatedAt
    }

    class RequestComment {
        - Long id
        - String text
        - LocalDateTime createdAt
    }

    class Notification {
        - Long id
        - String type
        - String title
        - String message
        - Boolean read
        - String relatedEntityType
        - Long relatedEntityId
        - LocalDateTime createdAt
        - LocalDateTime readAt
    }

    Request ..> RequestType : type
    Request ..> RequestStatus : status
}

User "1" -- "0..*" Request : author
Request "1" *-- "0..*" RequestComment : has
User "1" -- "0..*" RequestComment : author
User "1" -- "0..*" Notification : recipient

' ================ Оборудование ================

package "Оборудование" {

    enum EquipmentStatus {
        IN_STOCK
        ASSIGNED
        NEEDS_CONFIRMATION
        CONFIRMED
        IN_REPAIR
        REPLACEMENT_REQUESTED
        WRITTEN_OFF
    }

    enum EquipmentRequestKind {
        REPAIR
        REPLACEMENT
    }

    enum EquipmentRequestStatus {
        NEW
        IN_REVIEW
        APPROVED
        REJECTED
        DONE
    }

Equipment ..> EquipmentStatus : status
EquipmentRequest ..> EquipmentRequestKind : kind
EquipmentRequest ..> EquipmentRequestStatus : status

    class Equipment {
        - Long id
        - String inventoryNumber
        - String name
        - String type
        - EquipmentStatus status
        - LocalDateTime assignedAt
        - LocalDateTime confirmedAt
    }

    class EquipmentRequest {
        - Long id
        - EquipmentRequestKind kind
        - String description
        - EquipmentRequestStatus status
        - LocalDateTime createdAt
    }
}

User "0..1" -- "0..*" Equipment : assignedTo
Equipment "1" -- "0..*" EquipmentRequest : has
User "1" -- "0..*" EquipmentRequest : author

@enduml
```