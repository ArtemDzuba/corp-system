package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final Logger log = LogManager.getLogger(DatabaseInitializer.class);
    private final DatabaseConnection dbConnection;

    public DatabaseInitializer(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public void initialize() throws AppException {
        if (isSchemaExists()) {
            log.info("DatabaseInitializer: схема БД уже существует, инициализация пропущена");
            return;
        }

        log.info("DatabaseInitializer: инициализация схемы БД из schema.sql");
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
            if (is == null) {
                throw new AppException("Файл schema.sql не найден в resources");
            }

            StringBuilder sqlBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("--") || trimmed.isEmpty()) continue;
                    sqlBuilder.append(line).append("\n");
                }
            }

            String sql = sqlBuilder.toString();

            try (Connection conn = dbConnection.getConnection();
                 Statement stmt = conn.createStatement()) {
                for (String statement : sql.split(";")) {
                    String trimmed = statement.trim();
                    if (!trimmed.isEmpty()) {
                        try {
                            stmt.execute(trimmed);
                        } catch (SQLException e) {
                            if (!e.getMessage().contains("already exists")) {
                                log.warn("DatabaseInitializer: предупреждение при выполнении SQL: " + e.getMessage());
                            }
                        }
                    }
                }
            }
            log.info("DatabaseInitializer: схема БД успешно инициализирована");
        } catch (SQLException e) {
            throw new AppException("Ошибка инициализации БД: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new AppException("Ошибка чтения schema.sql: " + e.getMessage(), e);
        }
    }

    private boolean isSchemaExists() {
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'USER_ENTITY'")) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (AppException e) {
            log.warn("DatabaseInitializer: не удалось подключиться к БД: " + e.getMessage());
        } catch (SQLException e) {
            log.warn("DatabaseInitializer: ошибка проверки схемы: " + e.getMessage());
        }
        return false;
    }
}