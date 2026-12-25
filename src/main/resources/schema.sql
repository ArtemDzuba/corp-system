
DROP TABLE IF EXISTS training_enrollment;
DROP TABLE IF EXISTS training_course;
DROP TABLE IF EXISTS equipment_request;
DROP TABLE IF EXISTS equipment;
DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS request_comment;
DROP TABLE IF EXISTS request;
DROP TABLE IF EXISTS document_approval;
DROP TABLE IF EXISTS document;
DROP TABLE IF EXISTS user_entity;
DROP TABLE IF EXISTS department;


CREATE TABLE department (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            name VARCHAR(200) NOT NULL
);

CREATE TABLE user_entity (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             login VARCHAR(50) NOT NULL UNIQUE,
                             password_hash VARCHAR(255),
                             full_name VARCHAR(200),
                             email VARCHAR(100),
                             phone VARCHAR(20),
                             birth_date DATE,
                             position VARCHAR(100),
                             role VARCHAR(20) NOT NULL,
                             status VARCHAR(20) NOT NULL,
                             department_id BIGINT,
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             FOREIGN KEY (department_id) REFERENCES department(id)
);

CREATE TABLE training_course (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 title VARCHAR(200) NOT NULL,
                                 description TEXT,
                                 provider VARCHAR(200),
                                 start_date DATE,
                                 end_date DATE,
                                 status VARCHAR(20) NOT NULL
);

CREATE TABLE training_enrollment (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     status VARCHAR(20) NOT NULL,
                                     user_id BIGINT NOT NULL,
                                     course_id BIGINT NOT NULL,
                                     enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     completed_at TIMESTAMP,
                                     certificate_number VARCHAR(100),
                                     FOREIGN KEY (user_id) REFERENCES user_entity(id),
                                     FOREIGN KEY (course_id) REFERENCES training_course(id)
);


CREATE TABLE document (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          title VARCHAR(200) NOT NULL,
                          type VARCHAR(50),
                          status VARCHAR(20) NOT NULL,
                          template BOOLEAN DEFAULT FALSE,
                          archived BOOLEAN DEFAULT FALSE,
                          file_url VARCHAR(500),
                          owner_id BIGINT,
                          created_by_id BIGINT,
                          comment TEXT,
                          signature VARCHAR(500),
                          signed_at TIMESTAMP,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          FOREIGN KEY (owner_id) REFERENCES user_entity(id),
                          FOREIGN KEY (created_by_id) REFERENCES user_entity(id)
);

CREATE TABLE document_approval (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   order_index BIGINT,
                                   status VARCHAR(20) NOT NULL,
                                   document_id BIGINT NOT NULL,
                                   approver_id BIGINT,
                                   comment TEXT,
                                   decided_at TIMESTAMP,
                                   FOREIGN KEY (document_id) REFERENCES document(id) ON DELETE CASCADE,
                                   FOREIGN KEY (approver_id) REFERENCES user_entity(id)
);

CREATE TABLE request (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         type VARCHAR(30) NOT NULL,
                         status VARCHAR(30) NOT NULL,
                         title VARCHAR(200) NOT NULL,
                         description TEXT,
                         author_id BIGINT NOT NULL,
                         start_date DATE,
                         end_date DATE,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (author_id) REFERENCES user_entity(id)
);

CREATE TABLE request_comment (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 text TEXT NOT NULL,
                                 request_id BIGINT NOT NULL,
                                 author_id BIGINT NOT NULL,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 FOREIGN KEY (request_id) REFERENCES request(id) ON DELETE CASCADE,
                                 FOREIGN KEY (author_id) REFERENCES user_entity(id)
);

CREATE TABLE notification (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              type VARCHAR(50),
                              title VARCHAR(200),
                              message TEXT,
                              read BOOLEAN DEFAULT FALSE,
                              recipient_id BIGINT NOT NULL,
                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                              read_at TIMESTAMP,
                              FOREIGN KEY (recipient_id) REFERENCES user_entity(id)
);


CREATE TABLE equipment (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           inventory_number VARCHAR(50) UNIQUE,
                           name VARCHAR(200) NOT NULL,
                           type VARCHAR(50),
                           status VARCHAR(30) NOT NULL,
                           assigned_to_id BIGINT,
                           assigned_at TIMESTAMP,
                           confirmed_at TIMESTAMP,
                           FOREIGN KEY (assigned_to_id) REFERENCES user_entity(id)
);

CREATE TABLE equipment_request (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   kind VARCHAR(20) NOT NULL,
                                   description TEXT,
                                   status VARCHAR(20) NOT NULL,
                                   equipment_id BIGINT,
                                   author_id BIGINT NOT NULL,
                                   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   FOREIGN KEY (equipment_id) REFERENCES equipment(id),
                                   FOREIGN KEY (author_id) REFERENCES user_entity(id)
);


CREATE INDEX idx_user_login ON user_entity(login);
CREATE INDEX idx_user_department ON user_entity(department_id);
CREATE INDEX idx_document_owner ON document(owner_id);
CREATE INDEX idx_document_status ON document(status);
CREATE INDEX idx_request_author ON request(author_id);
CREATE INDEX idx_request_status ON request(status);
CREATE INDEX idx_notification_recipient ON notification(recipient_id);
CREATE INDEX idx_equipment_assigned ON equipment(assigned_to_id);