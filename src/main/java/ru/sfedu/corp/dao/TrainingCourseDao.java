package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.TrainingCourse;
import ru.sfedu.corp.beans.TrainingStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public class TrainingCourseDao {
    private static final Logger log = LogManager.getLogger(TrainingCourseDao.class);
    protected List<TrainingCourse> courses = new ArrayList<>();
    private long nextId = 1;

    public void addTrainingCourse(TrainingCourse course) throws AppException {
        try {
            log.debug("TrainingCourseDao.addTrainingCourse: добавление курса " + course.getTitle());
            if (course.getId() == null) {
                course.setId(nextId++);
            }
            courses.add(course);
            log.info("TrainingCourseDao.addTrainingCourse: курс добавлен с ID=" + course.getId());
        } catch (Exception e) {
            log.error("TrainingCourseDao.addTrainingCourse: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить курс", e);
        }
    }

    public TrainingCourse getTrainingCourseById(long id) throws AppException {
        log.debug("TrainingCourseDao.getTrainingCourseById: поиск по ID=" + id);
        for (TrainingCourse c : courses) {
            if (c.getId() != null && c.getId().equals(id)) {
                return c;
            }
        }
        throw new AppException("Курс с ID=" + id + " не найден");
    }

    public List<TrainingCourse> getAllTrainingCourses() throws AppException {
        log.debug("TrainingCourseDao.getAllTrainingCourses: получение всех курсов");
        return new ArrayList<>(courses);
    }

    public List<TrainingCourse> findCoursesByStatus(TrainingStatus status) throws AppException {
        log.debug("TrainingCourseDao.findCoursesByStatus: поиск курсов со статусом " + status);
        List<TrainingCourse> result = new ArrayList<>();
        for (TrainingCourse c : courses) {
            if (c.getStatus() == status) {
                result.add(c);
            }
        }
        return result;
    }

    public void updateTrainingCourse(TrainingCourse course) throws AppException {
        log.debug("TrainingCourseDao.updateTrainingCourse: обновление курса ID=" + course.getId());
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() != null && courses.get(i).getId().equals(course.getId())) {
                courses.set(i, course);
                log.info("TrainingCourseDao.updateTrainingCourse: курс обновлен");
                return;
            }
        }
        throw new AppException("Курс с ID=" + course.getId() + " не найден для обновления");
    }

    public void deleteTrainingCourse(long id) throws AppException {
        log.debug("TrainingCourseDao.deleteTrainingCourse: удаление курса ID=" + id);
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId() != null && courses.get(i).getId().equals(id)) {
                courses.remove(i);
                log.info("TrainingCourseDao.deleteTrainingCourse: курс удален");
                return;
            }
        }
        throw new AppException("Курс с ID=" + id + " не найден для удаления");
    }
    private DataProvider<TrainingCourse> dataProvider;
    public void setDataProvider(DataProvider<TrainingCourse> provider) { this.dataProvider = provider; }
    public void saveToStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.saveAll(this.courses);
    }
    public void loadFromStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        List<TrainingCourse> loaded = dataProvider.loadAll();
        this.courses.clear(); this.courses.addAll(loaded);
        if (!this.courses.isEmpty()) {
            long maxId = 0;
            for (TrainingCourse c : this.courses) { if (c.getId() != null && c.getId() > maxId) maxId = c.getId(); }
            this.nextId = maxId + 1;
        }
    }
    public TrainingCourse loadFromStorageById(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        return dataProvider.loadById(id);
    }
    public void updateInStorage(TrainingCourse entity) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.update(entity);
    }
    public void deleteFromStorage(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.deleteById(id);
    }
}