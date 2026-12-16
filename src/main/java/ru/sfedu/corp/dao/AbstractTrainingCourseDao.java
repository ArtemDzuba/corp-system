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
        log.debug("AbstractTrainingCourseDao.getTrainingCourseById: поиск по ID=" + id);
        for (TrainingCourse c : courses) {
            if (c.getId() != null && c.getId().equals(id)) {
                return c;
            }
        }
        throw new AppException("Курс с ID=" + id + " не найден");
    }

    public List<TrainingCourse> getAllTrainingCourses() throws AppException {
        log.debug("AbstractTrainingCourseDao.getAllTrainingCourses: получение всех курсов");
        return new ArrayList<>(courses);
    }

    public List<TrainingCourse> findCoursesByStatus(TrainingStatus status) throws AppException {
        log.debug("AbstractTrainingCourseDao.findCoursesByStatus: поиск курсов со статусом " + status);
        List<TrainingCourse> result = new ArrayList<>();
        for (TrainingCourse c : courses) {
            if (c.getStatus() == status) {
                result.add(c);
            }
        }
        return result;
    }

    public void updateTrainingCourse(TrainingCourse course) throws AppException {
        log.debug("AbstractTrainingCourseDao.updateTrainingCourse: обновление курса ID=" + course.getId());
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() != null && courses.get(i).getId().equals(course.getId())) {
                courses.set(i, course);
                log.info("AbstractTrainingCourseDao.updateTrainingCourse: курс обновлен");
                return;
            }
        }
        throw new AppException("Курс с ID=" + course.getId() + " не найден для обновления");
    }

    public void deleteTrainingCourse(Integer id) throws AppException {
        log.debug("AbstractTrainingCourseDao.deleteTrainingCourse: удаление курса ID=" + id);
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() != null && courses.get(i).getId().equals(id)) {
                courses.remove(i);
                log.info("AbstractTrainingCourseDao.deleteTrainingCourse: курс удален");
                return;
            }
        }
        throw new AppException("Курс с ID=" + id + " не найден для удаления");
    }
}