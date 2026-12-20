package ru.sfedu.corp.dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class XmlDataProvider<T> implements DataProvider<T> {
    private static final Logger log = LogManager.getLogger(XmlDataProvider.class);

    private final String filePath;
    private final ObjectMapper xmlMapper;
    private final Class<T> entityClass;

    public XmlDataProvider(String filePath, Class<T> entityClass) {
        this.filePath = filePath;
        this.entityClass = entityClass;
        this.xmlMapper = new XmlMapper();
        xmlMapper.registerModule(new JavaTimeModule());
        xmlMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);
        ((XmlMapper) xmlMapper).configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
        log.debug("XmlDataProvider: инициализация для " + entityClass.getSimpleName());
    }

    @Override
    public void save(T entity) throws AppException {
        List<T> list = loadAll();
        list.add(entity);
        saveAll(list);
    }

    @Override
    public T loadById(Long id) throws AppException {
        List<T> list = loadAll();
        for (T item : list) {
            if (getId(item).equals(id)) {
                return item;
            }
        }
        throw new AppException("Сущность с ID=" + id + " не найдена в XML");
    }

    @Override
    public void update(T entity) throws AppException {
        List<T> list = loadAll();
        Long id = getId(entity);
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (getId(list.get(i)).equals(id)) {
                list.set(i, entity);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new AppException("Сущность с ID=" + id + " не найдена для обновления");
        }
        saveAll(list);
    }

    @Override
    public void deleteById(Long id) throws AppException {
        List<T> list = loadAll();
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (getId(list.get(i)).equals(id)) {
                list.remove(i);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new AppException("Сущность с ID=" + id + " не найдена для удаления");
        }
        saveAll(list);
    }

    @Override
    public void saveAll(List<T> entities) throws AppException {
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent() != null ? path.getParent() : Paths.get("."));
            xmlMapper.writeValue(new File(filePath), entities);
            log.debug("XmlDataProvider: сохранено " + entities.size() + " сущностей в " + filePath);
        } catch (IOException e) {
            throw new AppException("Ошибка записи в XML: " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> loadAll() throws AppException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        try {
            @SuppressWarnings("unchecked")
            T[] array = (T[]) xmlMapper.readValue(new File(filePath), Array.newInstance(entityClass, 0).getClass());
            List<T> list = new ArrayList<>();
            for (T item : array) {
                list.add(item);
            }
            return list;
        } catch (IOException e) {
            throw new AppException("Ошибка чтения из XML: " + e.getMessage(), e);
        }
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    private Long getId(T entity) throws AppException {
        try {
            Method getIdMethod = entityClass.getMethod("getId");
            Object id = getIdMethod.invoke(entity);
            if (id instanceof Long) {
                return (Long) id;
            }
            throw new AppException("ID сущности не является типом Long");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Не удалось получить ID сущности: " + e.getMessage(), e);
        }
    }
}