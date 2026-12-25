package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractJdbcDao<T> {
    protected static final Logger log = LogManager.getLogger(AbstractJdbcDao.class);
    protected final DatabaseConnection dbConnection;

    public AbstractJdbcDao(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public abstract T save(T entity) throws AppException;

    public abstract T findById(Long id) throws AppException;

    public abstract List<T> findAll() throws AppException;

    public abstract void update(T entity) throws AppException;

    public abstract void deleteById(Long id) throws AppException;


    protected void setObjectForLong(PreparedStatement ps, int parameterIndex, Long value) throws SQLException {
        if (value != null) {
            ps.setLong(parameterIndex, value);
        } else {
            ps.setNull(parameterIndex, Types.BIGINT);
        }
    }

    protected void setObjectForDate(PreparedStatement ps, int parameterIndex, java.time.LocalDate value) throws SQLException {
        if (value != null) {
            ps.setDate(parameterIndex, Date.valueOf(value));
        } else {
            ps.setNull(parameterIndex, Types.DATE);
        }
    }

    protected void setObjectForTimestamp(PreparedStatement ps, int parameterIndex, java.time.LocalDateTime value) throws SQLException {
        if (value != null) {
            ps.setTimestamp(parameterIndex, Timestamp.valueOf(value));
        } else {
            ps.setNull(parameterIndex, Types.TIMESTAMP);
        }
    }

    protected void setObjectForString(PreparedStatement ps, int parameterIndex, String value) throws SQLException {
        if (value != null) {
            ps.setString(parameterIndex, value);
        } else {
            ps.setNull(parameterIndex, Types.VARCHAR);
        }
    }

    protected void setObjectForBoolean(PreparedStatement ps, int parameterIndex, Boolean value) throws SQLException {
        if (value != null) {
            ps.setBoolean(parameterIndex, value);
        } else {
            ps.setNull(parameterIndex, Types.BOOLEAN);
        }
    }

    protected void setObjectForInteger(PreparedStatement ps, int parameterIndex, Integer value) throws SQLException {
        if (value != null) {
            ps.setInt(parameterIndex, value);
        } else {
            ps.setNull(parameterIndex, Types.INTEGER);
        }
    }

    protected <E extends Enum<E>> void setObjectForEnum(PreparedStatement ps, int parameterIndex, E value) throws SQLException {
        if (value != null) {
            ps.setString(parameterIndex, value.name());
        } else {
            ps.setNull(parameterIndex, Types.VARCHAR);
        }
    }
}