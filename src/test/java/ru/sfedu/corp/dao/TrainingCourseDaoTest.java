package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.TrainingCourse;
import ru.sfedu.corp.beans.TrainingStatus;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDate;
import java.util.List;

public class TrainingCourseDaoTest {

    private AbstractTrainingCourseDao courseDao;

    @BeforeEach
    void setUp() {
        courseDao = new AbstractTrainingCourseDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление курса")
    void testAddTrainingCourse() {
        TrainingCourse course = new TrainingCourse();
        course.setTitle("Java для начинающих");
        course.setDescription("Основы Java");
        course.setProvider("Oracle");
        course.setStartDate(LocalDate.of(2026, 1, 15));
        course.setEndDate(LocalDate.of(2026, 3, 15));
        course.setStatus(TrainingStatus.PUBLISHED);

        assertDoesNotThrow(() -> courseDao.addTrainingCourse(course));
        assertNotNull(course.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких курсов")
    void testAddMultipleTrainingCourses() throws AppException {
        TrainingCourse course1 = new TrainingCourse();
        course1.setTitle("Java");
        course1.setStatus(TrainingStatus.PUBLISHED);
        courseDao.addTrainingCourse(course1);

        TrainingCourse course2 = new TrainingCourse();
        course2.setTitle("Python");
        course2.setStatus(TrainingStatus.PUBLISHED);
        courseDao.addTrainingCourse(course2);

        TrainingCourse course3 = new TrainingCourse();
        course3.setTitle("SQL");
        course3.setStatus(TrainingStatus.DRAFT);
        courseDao.addTrainingCourse(course3);

        List<TrainingCourse> all = courseDao.getAllTrainingCourses();
        assertEquals(3, all.size());
    }


    @Test
    @DisplayName("Позитивный тест: получение курса по ID")
    void testGetTrainingCourseById() throws AppException {
        TrainingCourse course = new TrainingCourse();
        course.setTitle("Тестовый курс");
        course.setStatus(TrainingStatus.PUBLISHED);
        courseDao.addTrainingCourse(course);

        TrainingCourse found = courseDao.getTrainingCourseById(course.getId());
        assertEquals("Тестовый курс", found.getTitle());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех курсов")
    void testGetAllTrainingCourses() throws AppException {
        TrainingCourse course1 = new TrainingCourse();
        course1.setTitle("Курс 1");
        course1.setStatus(TrainingStatus.PUBLISHED);
        courseDao.addTrainingCourse(course1);

        TrainingCourse course2 = new TrainingCourse();
        course2.setTitle("Курс 2");
        course2.setStatus(TrainingStatus.DRAFT);
        courseDao.addTrainingCourse(course2);

        List<TrainingCourse> all = courseDao.getAllTrainingCourses();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск курсов по статусу")
    void testFindCoursesByStatus() throws AppException {
        TrainingCourse course1 = new TrainingCourse();
        course1.setTitle("Курс 1");
        course1.setStatus(TrainingStatus.PUBLISHED);
        courseDao.addTrainingCourse(course1);

        TrainingCourse course2 = new TrainingCourse();
        course2.setTitle("Курс 2");
        course2.setStatus(TrainingStatus.DRAFT);
        courseDao.addTrainingCourse(course2);

        TrainingCourse course3 = new TrainingCourse();
        course3.setTitle("Курс 3");
        course3.setStatus(TrainingStatus.PUBLISHED);
        courseDao.addTrainingCourse(course3);

        List<TrainingCourse> published = courseDao.findCoursesByStatus(TrainingStatus.PUBLISHED);
        assertEquals(2, published.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление курса")
    void testUpdateTrainingCourse() throws AppException {
        TrainingCourse course = new TrainingCourse();
        course.setTitle("Старый заголовок");
        course.setStatus(TrainingStatus.DRAFT);
        courseDao.addTrainingCourse(course);

        course.setTitle("Новый заголовок");
        course.setStatus(TrainingStatus.PUBLISHED);
        assertDoesNotThrow(() -> courseDao.updateTrainingCourse(course));

        TrainingCourse updated = courseDao.getTrainingCourseById(course.getId());
        assertEquals("Новый заголовок", updated.getTitle());
        assertEquals(TrainingStatus.PUBLISHED, updated.getStatus());
    }

    @Test
    @DisplayName("Позитивный тест: удаление курса")
    void testDeleteTrainingCourse() throws AppException {
        TrainingCourse course = new TrainingCourse();
        course.setTitle("Для удаления");
        course.setStatus(TrainingStatus.DRAFT);
        courseDao.addTrainingCourse(course);

        Integer courseId = course.getId();
        assertDoesNotThrow(() -> courseDao.deleteTrainingCourse(courseId));
        assertThrows(AppException.class, () -> courseDao.getTrainingCourseById(courseId));
    }


    @Test
    @DisplayName("Негативный тест: поиск несуществующего курса по ID")
    void testGetTrainingCourseByIdNotFound() {
        assertThrows(AppException.class, () -> courseDao.getTrainingCourseById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск курсов с несуществующим статусом")
    void testFindCoursesByStatusEmpty() throws AppException {
        List<TrainingCourse> courses = courseDao.findCoursesByStatus(TrainingStatus.ARCHIVED);
        assertEquals(0, courses.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего курса")
    void testUpdateNonExistentCourse() {
        TrainingCourse course = new TrainingCourse();
        course.setId(999);
        course.setTitle("Фейковый");
        course.setStatus(TrainingStatus.DRAFT);

        assertThrows(AppException.class, () -> courseDao.updateTrainingCourse(course));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего курса")
    void testDeleteNonExistentCourse() {
        assertThrows(AppException.class, () -> courseDao.deleteTrainingCourse(999));
    }
}