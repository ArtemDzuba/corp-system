package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.TrainingCourse;
import ru.sfedu.corp.beans.TrainingStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractTrainingCourseDao {
    private static final Logger log = LogManager.getLogger(AbstractTrainingCourseDao.class);
    protected List<TrainingCourse> courses = new ArrayList<>();
    private int nextId = 1;

    public void addTrainingCourse(TrainingCourse course) throws AppException {
        try {
            log.debug("AbstractTrainingCourseDao.addTrainingCourse: добавление курса " + course.getTitle());
            if (course.getId() == null) {
                course.setId(nextId++);
            }
            courses.add(course);
            log.info("AbstractTrainingCourseDao.addTrainingCourse: курс добавлен с ID=" + course.getId());
        } catch (Exception e) {
            log.error("AbstractTrainingCourseDao.addTrainingCourse: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить курс", e);
        }
    }

    public TrainingCourse getTrainingCourseById(Integer id) throws AppException {
        try {
            log.debug("AbstractTrainingCourseDao.getTrainingCourseById: поиск по ID=" + id);
            return courses.stream()
                    .filter(c -> c.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new AppException("Курс с ID=" + id + " не найден"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractTrainingCourseDao.getTrainingCourseById: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска курса", e);
        }
    }

    public List<TrainingCourse> getAllTrainingCourses() throws AppException {
        try {
            log.debug("AbstractTrainingCourseDao.getAllTrainingCourses: получение всех курсов");
            return new ArrayList<>(courses);
        } catch (Exception e) {
            log.error("AbstractTrainingCourseDao.getAllTrainingCourses: ошибка - " + e.getMessage());
            throw new AppException("Ошибка получения списка курсов", e);
        }
    }

    public List<TrainingCourse> findCoursesByStatus(TrainingStatus status) throws AppException {
        try {
            log.debug("AbstractTrainingCourseDao.findCoursesByStatus: поиск курсов со статусом " + status);
            return courses.stream()
                    .filter(c -> c.getStatus() == status)
                    .toList();
        } catch (Exception e) {
            log.error("AbstractTrainingCourseDao.findCoursesByStatus: ошибка - " + e.getMessage());
            throw new AppException("Ошибка поиска курсов по статусу", e);
        }
    }

    public void updateTrainingCourse(TrainingCourse course) throws AppException {
        try {
            log.debug("AbstractTrainingCourseDao.updateTrainingCourse: обновление курса ID=" + course.getId());
            boolean updated = false;
            for (int i = 0; i < courses.size(); i++) {
                if (courses.get(i).getId().equals(course.getId())) {
                    courses.set(i, course);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Курс с ID=" + course.getId() + " не найден для обновления");
            }
            log.info("AbstractTrainingCourseDao.updateTrainingCourse: курс обновлен");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractTrainingCourseDao.updateTrainingCourse: ошибка - " + e.getMessage());
            throw new AppException("Ошибка обновления курса", e);
        }
    }

    public void deleteTrainingCourse(Integer id) throws AppException {
        try {
            log.debug("AbstractTrainingCourseDao.deleteTrainingCourse: удаление курса ID=" + id);
            boolean removed = courses.removeIf(c -> c.getId().equals(id));
            if (!removed) {
                throw new AppException("Курс с ID=" + id + " не найден для удаления");
            }
            log.info("AbstractTrainingCourseDao.deleteTrainingCourse: курс удален");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("AbstractTrainingCourseDao.deleteTrainingCourse: ошибка - " + e.getMessage());
            throw new AppException("Ошибка удаления курса", e);
        }
    }
}