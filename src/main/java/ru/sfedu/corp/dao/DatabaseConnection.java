package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final Logger log = LogManager.getLogger(DatabaseConnection.class);

    private final String url;
    private final String username;
    private final String password;

    public DatabaseConnection(Properties config) {
        this.url = config.getProperty("app.db.path");
        this.username = config.getProperty("app.db.username", "sa");
        this.password = config.getProperty("app.db.password", "");

        log.info("DatabaseConnection: инициализирована с URL: " + url);
    }

    public Connection getConnection() throws AppException {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new AppException("Не удалось получить подключение к БД: " + e.getMessage(), e);
        }
    }
}