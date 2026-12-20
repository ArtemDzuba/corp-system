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

    public CsvDataProvider(String filePath, Class<T> entityClass, String... fieldNames) {
        this.filePath = filePath;
        this.entityClass = entityClass;
        this.fieldNames = fieldNames;
        this.cache = new ArrayList<>();
        log.debug("CsvDataProvider: инициализация для " + entityClass.getSimpleName());
    }

    @Override
    public void save(T entity) throws AppException {
        loadCacheIfNeeded();
        cache.add(entity);
        saveCacheToFile();
    }

    @Override
    public T loadById(Long id) throws AppException {
        loadCacheIfNeeded();
        for (T entity : cache) {
            Long entityId = getId(entity);
            if (entityId.equals(id)) {
                return entity;
            }
        }
        throw new AppException("Сущность с ID=" + id + " не найдена в CSV");
    }

    @Override
    public void update(T entity) throws AppException {
        loadCacheIfNeeded();
        Long entityId = getId(entity);
        for (int i = 0; i < cache.size(); i++) {
            Long cacheId = getId(cache.get(i));
            if (cacheId.equals(entityId)) {
                cache.set(i, entity);
                saveCacheToFile();
                return;
            }
        }
        throw new AppException("Сущность с ID=" + entityId + " не найдена для обновления");
    }

    @Override
    public void deleteById(Long id) throws AppException {
        loadCacheIfNeeded();
        for (int i = 0; i < cache.size(); i++) {
            Long entityId = getId(cache.get(i));
            if (entityId.equals(id)) {
                cache.remove(i);
                saveCacheToFile();
                return;
            }
        }
        throw new AppException("Сущность с ID=" + id + " не найдена для удаления");
    }

    @Override
    public void saveAll(List<T> entities) throws AppException {
        cache = new ArrayList<>(entities);
        saveCacheToFile();
    }

    @Override
    public List<T> loadAll() throws AppException {
        loadCacheIfNeeded();
        return new ArrayList<>(cache);
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    private void loadCacheIfNeeded() throws AppException {
        if (cache.isEmpty()) {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
                    String header = reader.readLine(); // пропускаем заголовок
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.trim().isEmpty()) continue;
                        // parseEntity теперь выбросит AppException при ошибке, null не вернёт
                        T entity = parseEntity(line);
                        cache.add(entity);
                    }
                } catch (IOException e) {
                    throw new AppException("Ошибка чтения файла CSV: " + e.getMessage(), e);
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
        try {
            sb.append(getId(entity)).append(SEPARATOR);
        } catch (AppException e) {
            sb.append("").append(SEPARATOR);
        }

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

    private T parseEntity(String line) throws AppException {
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length < fieldNames.length + 1) {
            throw new AppException("Некорректная структура строки CSV (недостаточно полей): " + line);
        }

        try {
            T entity = entityClass.getDeclaredConstructor().newInstance();

            Long id = parseLong(parts[0]);
            entityClass.getMethod("setId", Long.class).invoke(entity, id);

            for (int i = 0; i < fieldNames.length; i++) {
                String value = parts[i + 1];
                if (!value.isEmpty()) {
                    String setterName = "set" + capitalize(fieldNames[i]);
                    try {
                        entityClass.getMethod(setterName, String.class).invoke(entity, value);
                    } catch (NoSuchMethodException e) {
                        // Игнорируем, если сеттер принимает не String (например, Enum)
                    }
                }
            }
            return entity;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка парсинга строки CSV: " + line + " - " + e.getMessage(), e);
        }
    }

    private Long getId(T entity) throws AppException {
        try {
            Method getIdMethod = entityClass.getMethod("getId");
            Object id = getIdMethod.invoke(entity);
            if (id instanceof Long) {
                return (Long) id;
            }
            throw new AppException("ID сущности не является типом Long. Получен: " + (id != null ? id.getClass() : "null"));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Не удалось получить ID сущности через рефлексию: " + e.getMessage(), e);
        }
    }

    private Long parseLong(String value) throws AppException {
        if (value == null || value.trim().isEmpty()) {
            throw new AppException("Пустое значение ID в CSV");
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            throw new AppException("Некорректное числовое значение ID в CSV: " + value, e);
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}