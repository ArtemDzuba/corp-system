package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcDataProvider<T> implements DataProvider<T> {
    private static final Logger log = LogManager.getLogger(JdbcDataProvider.class);

    private final AbstractJdbcDao<T> jdbcDao;
    private final String tableName;
    private final DatabaseConnection dbConnection;

    public JdbcDataProvider(AbstractJdbcDao<T> jdbcDao, String tableName) {
        this.jdbcDao = jdbcDao;
        this.tableName = tableName;
        this.dbConnection = jdbcDao.dbConnection;
    }

    @Override
    public void save(T entity) throws AppException {
        jdbcDao.save(entity);
        log.debug("JdbcDataProvider: сущность сохранена в таблицу " + tableName);
    }

    @Override
    public T loadById(Long id) throws AppException {
        return jdbcDao.findById(id);
    }

    @Override
    public void update(T entity) throws AppException {
        jdbcDao.update(entity);
    }

    @Override
    public void deleteById(Long id) throws AppException {
        jdbcDao.deleteById(id);
    }

    @Override
    public void saveAll(List<T> entities) throws AppException {
        if (jdbcDao == null) {
            throw new AppException("JDBC DAO не установлен в JdbcDataProvider");
        }

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<Long> dbIds = new ArrayList<>();
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT id FROM " + tableName)) {
                    while (rs.next()) {
                        dbIds.add(rs.getLong("id"));
                    }
                }

                List<Long> memoryIds = new ArrayList<>();
                for (T entity : entities) {
                    Long id = getIdFromEntity(entity);
                    if (id != null) {
                        memoryIds.add(id);
                    }
                }

                for (Long dbId : dbIds) {
                    if (!memoryIds.contains(dbId)) {
                        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + tableName + " WHERE id = ?")) {
                            ps.setLong(1, dbId);
                            ps.executeUpdate();
                        }
                    }
                }

                for (T entity : entities) {
                    Long id = getIdFromEntity(entity);
                    if (id != null && dbIds.contains(id)) {
                        jdbcDao.update(entity);
                    } else {
                        jdbcDao.save(entity);
                    }
                }

                conn.commit();
                log.info("JdbcDataProvider: синхронизировано " + entities.size() + " записей в " + tableName);

            } catch (SQLException e) {
                conn.rollback();
                throw new AppException("Ошибка синхронизации БД: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new AppException("Ошибка подключения к БД: " + e.getMessage(), e);
        }
    }

    private Long getIdFromEntity(T entity) throws AppException {
        try {
            java.lang.reflect.Method getIdMethod = entity.getClass().getMethod("getId");

            Object id = getIdMethod.invoke(entity);

            return (Long) id;

        } catch (NoSuchMethodException e) {
            throw new AppException("Критическая ошибка: у сущности " + entity.getClass().getSimpleName() +
                    " отсутствует метод getId(). Проверьте класс Bean.");
        } catch (IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
            throw new AppException("Ошибка при вызове метода getId() у сущности " + entity.getClass().getSimpleName() +
                    ": " + e.getMessage(), e);
        }
    }

    private boolean existsInDb(Connection conn, Long id) {
        try (java.sql.PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM " + tableName + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            log.warn("Ошибка проверки существования записи ID=" + id + ": " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<T> loadAll() throws AppException {
        return jdbcDao.findAll();
    }

    @Override
    public String getFilePath() {
        return "JDBC: table " + tableName;
    }
}