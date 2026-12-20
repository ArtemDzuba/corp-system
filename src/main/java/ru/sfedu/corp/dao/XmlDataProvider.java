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

/**
 * Универсальный XML-провайдер для сохранения сущностей в формате XML через Jackson.
 * Работает с любым типом сущности благодаря дженерикам.
 */
public class XmlDataProvider<T> implements DataProvider<T> {
    private static final Logger log = LogManager.getLogger(XmlDataProvider.class);

    private final String filePath;
    private final ObjectMapper xmlMapper;
    private final Class<T> entityClass;
    private List<T> cache;

    public XmlDataProvider(String filePath, Class<T> entityClass) {
        this.filePath = filePath;
        this.entityClass = entityClass;
        this.xmlMapper = new XmlMapper();
        xmlMapper.registerModule(new JavaTimeModule());
        xmlMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);
        ((XmlMapper) xmlMapper).configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
        this.cache = new ArrayList<>();
        log.debug("XmlDataProvider: инициализация для класса " + entityClass.getSimpleName() + " с файлом " + filePath);
    }

    @Override
    public void save(T entity) throws AppException {
        try {
            loadCacheIfNeeded();
            cache.add(entity);
            saveCacheToFile();
            log.info("XmlDataProvider: сущность сохранена в " + filePath);
        } catch (Exception e) {
            throw new AppException("Ошибка сохранения в XML: " + e.getMessage(), e);
        }
    }

    @Override
    public T loadById(Long id) throws AppException {
        try {
            loadCacheIfNeeded();
            for (T entity : cache) {
                Long entityId = getId(entity);
                if (entityId != null && entityId.equals(id)) {
                    return entity;
                }
            }
            throw new AppException("Сущность с ID=" + id + " не найдена в " + filePath);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка загрузки из XML: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(T entity) throws AppException {
        try {
            loadCacheIfNeeded();
            Long entityId = getId(entity);
            boolean updated = false;
            for (int i = 0; i < cache.size(); i++) {
                Long cacheId = getId(cache.get(i));
                if (cacheId != null && cacheId.equals(entityId)) {
                    cache.set(i, entity);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new AppException("Сущность с ID=" + entityId + " не найдена для обновления");
            }
            saveCacheToFile();
            log.info("XmlDataProvider: сущность обновлена в " + filePath);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка обновления в XML: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try {
            loadCacheIfNeeded();
            boolean removed = false;
            for (int i = 0; i < cache.size(); i++) {
                Long entityId = getId(cache.get(i));
                if (entityId != null && entityId.equals(id)) {
                    cache.remove(i);
                    removed = true;
                    break;
                }
            }
            if (!removed) {
                throw new AppException("Сущность с ID=" + id + " не найдена для удаления");
            }
            saveCacheToFile();
            log.info("XmlDataProvider: сущность удалена из " + filePath);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка удаления из XML: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveAll(List<T> entities) throws AppException {
        try {
            cache = new ArrayList<>(entities);
            saveCacheToFile();
            log.info("XmlDataProvider: сохранено " + entities.size() + " сущностей в " + filePath);
        } catch (Exception e) {
            throw new AppException("Ошибка сохранения в XML: " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> loadAll() throws AppException {
        try {
            loadCacheIfNeeded();
            return new ArrayList<>(cache);
        } catch (Exception e) {
            throw new AppException("Ошибка загрузки из XML: " + e.getMessage(), e);
        }
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    // === Вспомогательные методы ===

    private void loadCacheIfNeeded() throws AppException {
        if (cache.isEmpty()) {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                try {
                    @SuppressWarnings("unchecked")
                    T[] array = (T[]) xmlMapper.readValue(new File(filePath),
                            Array.newInstance(entityClass, 0).getClass());
                    for (T item : array) {
                        cache.add(item);
                    }
                    log.debug("XmlDataProvider: загружено " + cache.size() + " сущностей из кэша");
                } catch (IOException e) {
                    throw new AppException("Ошибка загрузки из XML: " + e.getMessage(), e);
                }
            }
        }
    }

    private void saveCacheToFile() throws AppException {
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent() != null ? path.getParent() : Paths.get("."));
            xmlMapper.writeValue(new File(filePath), cache);
        } catch (IOException e) {
            throw new AppException("Ошибка сохранения в XML: " + e.getMessage(), e);
        }
    }

    private Long getId(T entity) throws AppException {
        try {
            Method getIdMethod = entityClass.getMethod("getId");
            Object id = getIdMethod.invoke(entity);
            if (id instanceof Long) {
                return (Long) id;
            }
            throw new AppException("ID сущности не является Long");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Не удалось получить ID сущности: " + e.getMessage(), e);
        }
    }
}