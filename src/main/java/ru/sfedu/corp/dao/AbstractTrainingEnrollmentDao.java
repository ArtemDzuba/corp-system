package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.TrainingEnrollment;
import ru.sfedu.corp.beans.EnrollmentStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractTrainingEnrollmentDao {
    private static final Logger log = LogManager.getLogger(AbstractTrainingEnrollmentDao.class);
    protected List<TrainingEnrollment> enrollments = new ArrayList<>();
    private int nextId = 1;

    public void addTrainingEnrollment(TrainingEnrollment enrollment) throws AppException {
        try {
            log.debug("AbstractTrainingEnrollmentDao.addTrainingEnrollment: добавление записи на курс");
            if (enrollment.getId() == null) {
                enrollment.setId(nextId++);
            }
            enrollments.add(enrollment);
            log.info("AbstractTrainingEnrollmentDao.addTrainingEnrollment: запись добавлена с ID=" + enrollment.getId());
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.addTrainingEnrollment: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить запись на курс", e);
        }
    }

    public TrainingEnrollment getTrainingEnrollmentById(Integer id) throws AppException {
        log.debug("AbstractTrainingEnrollmentDao.getTrainingEnrollmentById: поиск по ID=" + id);
        for (TrainingEnrollment e : enrollments) {
            if (e.getId() != null && e.getId().equals(id)) {
                return e;
            }
        }
        throw new AppException("Запись с ID=" + id + " не найдена");
    }

    public List<TrainingEnrollment> getAllTrainingEnrollments() throws AppException {
        log.debug("AbstractTrainingEnrollmentDao.getAllTrainingEnrollments: получение всех записей");
        return new ArrayList<>(enrollments);
    }

    public List<TrainingEnrollment> findEnrollmentsByStatus(EnrollmentStatus status) throws AppException {
        log.debug("AbstractTrainingEnrollmentDao.findEnrollmentsByStatus: поиск записей со статусом " + status);
        List<TrainingEnrollment> result = new ArrayList<>();
        for (TrainingEnrollment e : enrollments) {
            if (e.getStatus() == status) {
                result.add(e);
            }
        }
        return result;
    }

    public List<TrainingEnrollment> findEnrollmentsByUser(Integer userId) throws AppException {
        log.debug("AbstractTrainingEnrollmentDao.findEnrollmentsByUser: поиск записей пользователя ID=" + userId);
        List<TrainingEnrollment> result = new ArrayList<>();
        for (TrainingEnrollment e : enrollments) {
            if (e.getUserId() != null && e.getUserId().equals(userId)) {
                result.add(e);
            }
        }
        return result;
    }

    public List<TrainingEnrollment> findEnrollmentsByCourse(Integer courseId) throws AppException {
        log.debug("AbstractTrainingEnrollmentDao.findEnrollmentsByCourse: поиск записей курса ID=" + courseId);
        List<TrainingEnrollment> result = new ArrayList<>();
        for (TrainingEnrollment e : enrollments) {
            if (e.getCourseId() != null && e.getCourseId().equals(courseId)) {
                result.add(e);
            }
        }
        return result;
    }

    public void updateTrainingEnrollment(TrainingEnrollment enrollment) throws AppException {
        log.debug("AbstractTrainingEnrollmentDao.updateTrainingEnrollment: обновление записи ID=" + enrollment.getId());
        for (int i = 0; i < enrollments.size(); i++) {
            if (enrollments.get(i).getId() != null && enrollments.get(i).getId().equals(enrollment.getId())) {
                enrollments.set(i, enrollment);
                log.info("AbstractTrainingEnrollmentDao.updateTrainingEnrollment: запись обновлена");
                return;
            }
        }
        throw new AppException("Запись с ID=" + enrollment.getId() + " не найдена для обновления");
    }

    public void deleteTrainingEnrollment(Integer id) throws AppException {
        log.debug("AbstractTrainingEnrollmentDao.deleteTrainingEnrollment: удаление записи ID=" + id);
        for (int i = 0; i < enrollments.size(); i++) {
            if (enrollments.get(i).getId() != null && enrollments.get(i).getId().equals(id)) {
                enrollments.remove(i);
                log.info("AbstractTrainingEnrollmentDao.deleteTrainingEnrollment: запись удалена");
                return;
            }
        }
        throw new AppException("Запись с ID=" + id + " не найдена для удаления");
    }
}