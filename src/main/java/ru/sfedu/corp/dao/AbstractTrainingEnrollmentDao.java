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
        try {
            log.debug("AbstractTrainingEnrollmentDao.getTrainingEnrollmentById: поиск по ID=" + id);
            return enrollments.stream()
                    .filter(e -> e.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Запись с ID=" + id + " не найдена"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.getTrainingEnrollmentById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска записи", e);
        }
    }

    public List<TrainingEnrollment> getAllTrainingEnrollments() throws AppException {
        try {
            log.debug("AbstractTrainingEnrollmentDao.getAllTrainingEnrollments: получение всех записей");
            return new ArrayList<>(enrollments);
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.getAllTrainingEnrollments: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка записей", e);
        }
    }

    public List<TrainingEnrollment> findEnrollmentsByStatus(EnrollmentStatus status) throws AppException {
        try {
            log.debug("AbstractTrainingEnrollmentDao.findEnrollmentsByStatus: поиск записей со статусом " + status);
            return enrollments.stream()
                    .filter(e -> e.getStatus() == status)
                    .toList();
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.findEnrollmentsByStatus: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска записей по статусу", e);
        }
    }

    public List<TrainingEnrollment> findEnrollmentsByUser(Integer userId) throws AppException {
        try {
            log.debug("AbstractTrainingEnrollmentDao.findEnrollmentsByUser: поиск записей пользователя ID=" + userId);
            return enrollments.stream()
                    .filter(e -> e.getUserId() != null && e.getUserId().equals(userId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.findEnrollmentsByUser: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска записей по пользователю", e);
        }
    }

    public List<TrainingEnrollment> findEnrollmentsByCourse(Integer courseId) throws AppException {
        try {
            log.debug("AbstractTrainingEnrollmentDao.findEnrollmentsByCourse: поиск записей курса ID=" + courseId);
            return enrollments.stream()
                    .filter(e -> e.getCourseId() != null && e.getCourseId().equals(courseId))
                    .toList();
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.findEnrollmentsByCourse: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска записей по курсу", e);
        }
    }

    public void updateTrainingEnrollment(TrainingEnrollment enrollment) throws AppException {
        try {
            log.debug("AbstractTrainingEnrollmentDao.updateTrainingEnrollment: обновление записи ID=" + enrollment.getId());
            boolean updated = false;
            for (int i = 0; i < enrollments.size(); i++) {
                if (enrollments.get(i).getId().equals(enrollment.getId())) {
                    enrollments.set(i, enrollment);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Запись с ID=" + enrollment.getId() + " не найдена для обновления");
            }
            log.info("AbstractTrainingEnrollmentDao.updateTrainingEnrollment: запись обновлена");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.updateTrainingEnrollment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления записи", e);
        }
    }

    public void deleteTrainingEnrollment(Integer id) throws AppException {
        try {
            log.debug("AbstractTrainingEnrollmentDao.deleteTrainingEnrollment: удаление записи ID=" + id);
            boolean removed = enrollments.removeIf(e -> e.getId().equals(id));
            if (!removed) {
                throw new AppException("Запись с ID=" + id + " не найдена для удаления");
            }
            log.info("AbstractTrainingEnrollmentDao.deleteTrainingEnrollment: запись удалена");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractTrainingEnrollmentDao.deleteTrainingEnrollment: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления записи", e);
        }
    }
}