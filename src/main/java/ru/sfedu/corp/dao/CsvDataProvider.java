package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.exception.AppException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CsvDataProvider implements DataProvider<User> {
    private static final Logger log = LogManager.getLogger(CsvDataProvider.class);
    private static final String SEPARATOR = ";";
    private static final String HEADER = "id;login;fullName;email;role;status;departmentId";

    private final String filePath;

    public CsvDataProvider(String filePath) {
        this.filePath = filePath;
        log.debug("CsvDataProvider: инициализация с файлом " + filePath);
    }

    @Override
    public void saveAll(List<User> users) throws AppException {
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent() != null ? path.getParent() : Paths.get("."));

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
                writer.write(HEADER);
                writer.newLine();

                for (User user : users) {
                    String line = formatUser(user);
                    writer.write(line);
                    writer.newLine();
                }
            }
            log.info("CsvDataProvider: сохранено " + users.size() + " пользователей в " + filePath);
        } catch (IOException e) {
            log.error("CsvDataProvider: ошибка сохранения - " + e.getMessage());
            throw new AppException("Ошибка сохранения в CSV", e);
        }
    }

    @Override
    public List<User> loadAll() throws AppException {
        List<User> users = new ArrayList<>();
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            log.warn("CsvDataProvider: файл " + filePath + " не найден, возвращаем пустой список");
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // пропускаем заголовок

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                User user = parseUser(line);
                if (user != null) {
                    users.add(user);
                }
            }
            log.info("CsvDataProvider: загружено " + users.size() + " пользователей из " + filePath);
        } catch (IOException e) {
            log.error("CsvDataProvider: ошибка загрузки - " + e.getMessage());
            throw new AppException("Ошибка загрузки из CSV", e);
        }

        return users;
    }

    @Override
    public String getFilePath() {
        return filePath;
    }

    private String formatUser(User user) {
        return String.join(SEPARATOR,
                safe(user.getId()),
                safe(user.getLogin()),
                safe(user.getFullName()),
                safe(user.getEmail()),
                user.getRole() != null ? user.getRole().name() : "",
                user.getStatus() != null ? user.getStatus().name() : "",
                safe(user.getDepartmentId())
        );
    }

    private User parseUser(String line) {
        try {
            String[] parts = line.split(SEPARATOR, -1);
            if (parts.length < 7) {
                log.warn("CsvDataProvider: некорректная строка: " + line);
                return null;
            }

            User user = new User();
            user.setId(parseInteger(parts[0]));
            user.setLogin(parts[1]);
            user.setFullName(parts[2]);
            user.setEmail(parts[3]);
            user.setRole(parts[4].isEmpty() ? null : ru.sfedu.corp.beans.UserRole.valueOf(parts[4]));
            user.setStatus(parts[5].isEmpty() ? null : ru.sfedu.corp.beans.UserStatus.valueOf(parts[5]));
            user.setDepartmentId(parseInteger(parts[6]));

            return user;
        } catch (Exception e) {
            log.error("CsvDataProvider: ошибка парсинга строки: " + line + " - " + e.getMessage());
            return null;
        }
    }

    private String safe(Object value) {
        return value != null ? value.toString() : "";
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}