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

    public CsvDataProvider(String filePath, Class<T> entityClass, String... fieldNames) {
        this.filePath = filePath;
        this.entityClass = entityClass;
        this.fieldNames = fieldNames;
        log.debug("CsvDataProvider: инициализация для " + entityClass.getSimpleName());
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
        throw new AppException("Сущность с ID=" + id + " не найдена в CSV");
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

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
                writer.write("id" + SEPARATOR + String.join(SEPARATOR, fieldNames));
                writer.newLine();
                for (T entity : entities) {
                    writer.write(formatEntity(entity));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new AppException("Ошибка записи в CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> loadAll() throws AppException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        List<T> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String header = reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                list.add(parseEntity(line));
            }
        } catch (IOException e) {
            throw new AppException("Ошибка чтения из CSV: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    private String formatEntity(T entity) {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append(getId(entity)).append(SEPARATOR);
        } catch (AppException e) {
            log.error("CsvDataProvider: не удалось получить ID сущности при записи: " + e.getMessage());
            sb.append("ERROR").append(SEPARATOR);
        }

        for (int i = 0; i < fieldNames.length; i++) {
            try {
                String getterName = "get" + capitalize(fieldNames[i]);
                Method getter = entityClass.getMethod(getterName);
                Object value = getter.invoke(entity);
                sb.append(value != null ? value.toString() : "");
            } catch (Exception e) {
                log.warn("CsvDataProvider: ошибка получения значения поля '" + fieldNames[i] +
                        "' при записи: " + e.getMessage());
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
            throw new AppException("Некорректная структура строки CSV: " + line);
        }

        try {
            T entity = entityClass.getDeclaredConstructor().newInstance();

            Long id = parseLong(parts[0]);
            entityClass.getMethod("setId", Long.class).invoke(entity, id);

            for (int i = 0; i < fieldNames.length; i++) {
                String value = parts[i + 1];
                if (value.isEmpty()) continue;

                String fieldName = fieldNames[i];
                String setterName = "set" + capitalize(fieldName);

                Method setter = findSetter(setterName);

                Class<?> paramType = setter.getParameterTypes()[0];
                Object convertedValue = convertStringToType(value, paramType, fieldName);
                setter.invoke(entity, convertedValue);
            }
            return entity;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("Ошибка парсинга строки CSV: " + line + " - " + e.getMessage(), e);
        }
    }

    private Method findSetter(String setterName) throws AppException {
        for (Method method : entityClass.getMethods()) {
            if (method.getName().equals(setterName) && method.getParameterCount() == 1) {
                return method;
            }
        }
        throw new AppException("Критическая ошибка конфигурации: в классе " + entityClass.getSimpleName() +
                " не найден метод-сеттер '" + setterName + "'. Проверьте имена полей в CSV и Java-классе.");
    }

    private Object convertStringToType(String value, Class<?> type, String fieldName) throws AppException {
        try {
            if (type == String.class) {
                return value;
            } else if (type == Long.class || type == long.class) {
                return Long.parseLong(value);
            } else if (type == Integer.class || type == int.class) {
                return Integer.parseInt(value);
            } else if (type == Boolean.class || type == boolean.class) {
                return Boolean.parseBoolean(value);
            } else if (type == Double.class || type == double.class) {
                return Double.parseDouble(value);
            } else if (type == Float.class || type == float.class) {
                return Float.parseFloat(value);
            } else if (type == java.time.LocalDate.class) {
                return java.time.LocalDate.parse(value);
            } else if (type == java.time.LocalDateTime.class) {
                return java.time.LocalDateTime.parse(value);
            } else if (type.isEnum()) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object enumValue = Enum.valueOf((Class<Enum>) type, value);
                return enumValue;
            } else {
                throw new AppException("Неподдерживаемый тип данных '" + type.getSimpleName() +
                        "' для поля '" + fieldName + "'. Добавьте обработку этого типа в CsvDataProvider.");
            }
        } catch (Exception e) {
            throw new AppException("Не удалось конвертировать значение '" + value +
                    "' в тип " + type.getSimpleName() + " для поля '" + fieldName + "'", e);
        }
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