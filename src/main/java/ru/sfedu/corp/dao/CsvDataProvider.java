package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

import java.io.*;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvDataProvider<T> implements DataProvider<T> {
    private static final Logger log = LogManager.getLogger(CsvDataProvider.class);
    private static final String SEPARATOR = ";";

    private final String filePath;
    private final Class<T> entityClass;
    private final String[] fieldNames;
    private List<T> cache;

    // Конструктор с дженериком <T>
    public CsvDataProvider(String filePath, Class<T> entityClass, String... fieldNames) {
        this.filePath = filePath;
        this.entityClass = entityClass;
        this.fieldNames = fieldNames;
        this.cache = new ArrayList<>();
        log.debug("CsvDataProvider: инициализация для " + entityClass.getSimpleName());
    }

    @Override
    public void save(T entity) throws AppException {
        try {
            loadCacheIfNeeded();
            cache.add(entity);
            saveCacheToFile();
        } catch (Exception e) {
            throw new AppException("Ошибка сохранения в CSV: " + e.getMessage(), e);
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
            throw new AppException("Сущность с ID=" + id + " не найдена в CSV");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка загрузки из CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(T entity) throws AppException {
        try {
            loadCacheIfNeeded();
            Long entityId = getId(entity);
            for (int i = 0; i < cache.size(); i++) {
                Long cacheId = getId(cache.get(i));
                if (cacheId != null && cacheId.equals(entityId)) {
                    cache.set(i, entity);
                    saveCacheToFile();
                    return;
                }
            }
            throw new AppException("Сущность с ID=" + entityId + " не найдена для обновления");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка обновления в CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try {
            loadCacheIfNeeded();
            for (int i = 0; i < cache.size(); i++) {
                Long entityId = getId(cache.get(i));
                if (entityId != null && entityId.equals(id)) {
                    cache.remove(i);
                    saveCacheToFile();
                    return;
                }
            }
            throw new AppException("Сущность с ID=" + id + " не найдена для удаления");
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка удаления из CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveAll(List<T> entities) throws AppException {
        try {
            cache = new ArrayList<>(entities);
            saveCacheToFile();
        } catch (Exception e) {
            throw new AppException("Ошибка сохранения всех в CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> loadAll() throws AppException {
        try {
            loadCacheIfNeeded();
            return new ArrayList<>(cache);
        } catch (Exception e) {
            throw new AppException("Ошибка загрузки всех из CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    // --- Вспомогательные методы ---

    private void loadCacheIfNeeded() throws AppException {
        if (cache.isEmpty()) {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                    String header = reader.readLine(); // пропускаем заголовок
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.trim().isEmpty()) continue;
                        T entity = parseEntity(line);
                        if (entity != null) {
                            cache.add(entity);
                        }
                    }
                } catch (IOException e) {
                    throw new AppException("Ошибка чтения CSV: " + e.getMessage(), e);
                }
            }
        }
    }

    private void saveCacheToFile() throws AppException {
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent() != null ? path.getParent() : Paths.get("."));

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
                writer.write("id" + SEPARATOR + String.join(SEPARATOR, fieldNames));
                writer.newLine();

                for (T entity : cache) {
                    writer.write(formatEntity(entity));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new AppException("Ошибка записи в CSV: " + e.getMessage(), e);
        }
    }

    private String formatEntity(T entity) {
        StringBuilder sb = new StringBuilder();
        sb.append(getId(entity)).append(SEPARATOR);

        for (int i = 0; i < fieldNames.length; i++) {
            try {
                String getterName = "get" + capitalize(fieldNames[i]);
                Method getter = entityClass.getMethod(getterName);
                Object value = getter.invoke(entity);
                sb.append(value != null ? value.toString() : "");
            } catch (Exception e) {
                sb.append("");
            }
            if (i < fieldNames.length - 1) {
                sb.append(SEPARATOR);
            }
        }
        return sb.toString();
    }

    private T parseEntity(String line) {
        try {
            String[] parts = line.split(SEPARATOR, -1);
            if (parts.length < fieldNames.length + 1) return null;

            T entity = entityClass.getDeclaredConstructor().newInstance();

            Integer id = parseInteger(parts[0]);
            if (id != null) {
                entityClass.getMethod("setId", Integer.class).invoke(entity, id);
            }

            for (int i = 0; i < fieldNames.length; i++) {
                String value = parts[i + 1];
                if (!value.isEmpty()) {
                    String setterName = "set" + capitalize(fieldNames[i]);
                    try {
                        entityClass.getMethod(setterName, String.class).invoke(entity, value);
                    } catch (NoSuchMethodException e) {
                        // Если поле не String (например, Enum), пытаемся найти метод с правильным типом
                        // Для простоты в рамках лабы, если это не срабатывает, поле остаётся null
                    }
                }
            }
            return entity;
        } catch (Exception e) {
            log.warn("CsvDataProvider: ошибка парсинга строки: " + line);
            return null;
        }
    }

    private Long getId(T entity) {
        try {
            Method getIdMethod = entityClass.getMethod("getId");
            Object id = getIdMethod.invoke(entity);
            return id instanceof Long ? (Long) id : null;
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}