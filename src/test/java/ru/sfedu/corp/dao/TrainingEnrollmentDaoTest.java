package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.TrainingEnrollment;
import ru.sfedu.corp.beans.EnrollmentStatus;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;

public class TrainingEnrollmentDaoTest {

    private AbstractTrainingEnrollmentDao enrollmentDao;

    @BeforeEach
    void setUp() {
        enrollmentDao = new AbstractTrainingEnrollmentDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление записи на курс")
    void testAddTrainingEnrollment() {
        TrainingEnrollment enrollment = new TrainingEnrollment();
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollment.setUserId(1L);
        enrollment.setCourseId(1L);

        assertDoesNotThrow(() -> enrollmentDao.addTrainingEnrollment(enrollment));
        assertNotNull(enrollment.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких записей")
    void testAddMultipleEnrollments() throws AppException {
        TrainingEnrollment e1 = new TrainingEnrollment();
        e1.setStatus(EnrollmentStatus.ENROLLED);
        e1.setUserId(1L);
        e1.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(e1);

        TrainingEnrollment e2 = new TrainingEnrollment();
        e2.setStatus(EnrollmentStatus.IN_PROGRESS);
        e2.setUserId(2L);
        e2.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(e2);

        TrainingEnrollment e3 = new TrainingEnrollment();
        e3.setStatus(EnrollmentStatus.PASSED);
        e3.setUserId(1L);
        e3.setCourseId(2L);
        enrollmentDao.addTrainingEnrollment(e3);

        List<TrainingEnrollment> all = enrollmentDao.getAllTrainingEnrollments();
        assertEquals(3, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: получение записи по ID")
    void testGetTrainingEnrollmentById() throws AppException {
        TrainingEnrollment enrollment = new TrainingEnrollment();
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setUserId(1L);
        enrollment.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(enrollment);

        TrainingEnrollment found = enrollmentDao.getTrainingEnrollmentById(enrollment.getId());
        assertEquals(EnrollmentStatus.ENROLLED, found.getStatus());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех записей")
    void testGetAllTrainingEnrollments() throws AppException {
        TrainingEnrollment e1 = new TrainingEnrollment();
        e1.setStatus(EnrollmentStatus.ENROLLED);
        e1.setUserId(1L);
        e1.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(e1);

        TrainingEnrollment e2 = new TrainingEnrollment();
        e2.setStatus(EnrollmentStatus.PASSED);
        e2.setUserId(2L);
        e2.setCourseId(2L);
        enrollmentDao.addTrainingEnrollment(e2);

        List<TrainingEnrollment> all = enrollmentDao.getAllTrainingEnrollments();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск записей по статусу")
    void testFindEnrollmentsByStatus() throws AppException {
        TrainingEnrollment e1 = new TrainingEnrollment();
        e1.setStatus(EnrollmentStatus.ENROLLED);
        e1.setUserId(1L);
        e1.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(e1);

        TrainingEnrollment e2 = new TrainingEnrollment();
        e2.setStatus(EnrollmentStatus.IN_PROGRESS);
        e2.setUserId(2L);
        e2.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(e2);

        TrainingEnrollment e3 = new TrainingEnrollment();
        e3.setStatus(EnrollmentStatus.ENROLLED);
        e3.setUserId(3L);
        e3.setCourseId(2L);
        enrollmentDao.addTrainingEnrollment(e3);

        List<TrainingEnrollment> enrolled = enrollmentDao.findEnrollmentsByStatus(EnrollmentStatus.ENROLLED);
        assertEquals(2, enrolled.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск записей пользователя")
    void testFindEnrollmentsByUser() throws AppException {
        Long userId = 1L;

        TrainingEnrollment e1 = new TrainingEnrollment();
        e1.setStatus(EnrollmentStatus.ENROLLED);
        e1.setUserId(userId);
        e1.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(e1);

        TrainingEnrollment e2 = new TrainingEnrollment();
        e2.setStatus(EnrollmentStatus.PASSED);
        e2.setUserId(userId);
        e2.setCourseId(2L);
        enrollmentDao.addTrainingEnrollment(e2);

        TrainingEnrollment e3 = new TrainingEnrollment();
        e3.setStatus(EnrollmentStatus.ENROLLED);
        e3.setUserId(2L); // Другой пользователь
        e3.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(e3);

        List<TrainingEnrollment> userEnrollments = enrollmentDao.findEnrollmentsByUser(userId);
        assertEquals(2, userEnrollments.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск записей на курс")
    void testFindEnrollmentsByCourse() throws AppException {
        Long courseId = 1L;

        TrainingEnrollment e1 = new TrainingEnrollment();
        e1.setStatus(EnrollmentStatus.ENROLLED);
        e1.setUserId(1L);
        e1.setCourseId(courseId);
        enrollmentDao.addTrainingEnrollment(e1);

        TrainingEnrollment e2 = new TrainingEnrollment();
        e2.setStatus(EnrollmentStatus.IN_PROGRESS);
        e2.setUserId(2L);
        e2.setCourseId(courseId);
        enrollmentDao.addTrainingEnrollment(e2);

        TrainingEnrollment e3 = new TrainingEnrollment();
        e3.setStatus(EnrollmentStatus.ENROLLED);
        e3.setUserId(3L);
        e3.setCourseId(2L); // Другой курс
        enrollmentDao.addTrainingEnrollment(e3);

        List<TrainingEnrollment> courseEnrollments = enrollmentDao.findEnrollmentsByCourse(courseId);
        assertEquals(2, courseEnrollments.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление записи")
    void testUpdateTrainingEnrollment() throws AppException {
        TrainingEnrollment enrollment = new TrainingEnrollment();
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setUserId(1L);
        enrollment.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(enrollment);

        enrollment.setStatus(EnrollmentStatus.IN_PROGRESS);
        assertDoesNotThrow(() -> enrollmentDao.updateTrainingEnrollment(enrollment));

        TrainingEnrollment updated = enrollmentDao.getTrainingEnrollmentById(enrollment.getId());
        assertEquals(EnrollmentStatus.IN_PROGRESS, updated.getStatus());
    }

    @Test
    @DisplayName("Позитивный тест: удаление записи")
    void testDeleteTrainingEnrollment() throws AppException {
        TrainingEnrollment enrollment = new TrainingEnrollment();
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setUserId(1L);
        enrollment.setCourseId(1L);
        enrollmentDao.addTrainingEnrollment(enrollment);

        Long enrollmentId = enrollment.getId();
        assertDoesNotThrow(() -> enrollmentDao.deleteTrainingEnrollment(enrollmentId));
        assertThrows(AppException.class, () -> enrollmentDao.getTrainingEnrollmentById(enrollmentId));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующей записи по ID")
    void testGetTrainingEnrollmentByIdNotFound() {
        assertThrows(AppException.class, () -> enrollmentDao.getTrainingEnrollmentById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск записей несуществующего пользователя")
    void testFindEnrollmentsByUserNotFound() throws AppException {
        List<TrainingEnrollment> enrollments = enrollmentDao.findEnrollmentsByUser(999);
        assertEquals(0, enrollments.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: поиск записей на несуществующий курс")
    void testFindEnrollmentsByCourseNotFound() throws AppException {
        List<TrainingEnrollment> enrollments = enrollmentDao.findEnrollmentsByCourse(999);
        assertEquals(0, enrollments.size());
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующей записи")
    void testUpdateNonExistentEnrollment() {
        TrainingEnrollment enrollment = new TrainingEnrollment();
        enrollment.setId(999L);
        enrollment.setStatus(EnrollmentStatus.ENROLLED);

        assertThrows(AppException.class, () -> enrollmentDao.updateTrainingEnrollment(enrollment));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующей записи")
    void testDeleteNonExistentEnrollment() {
        assertThrows(AppException.class, () -> enrollmentDao.deleteTrainingEnrollment(999));
    }
}