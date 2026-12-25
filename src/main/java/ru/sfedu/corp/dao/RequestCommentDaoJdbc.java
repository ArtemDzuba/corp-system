package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.RequestComment;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestCommentDaoJdbc extends AbstractJdbcDao<RequestComment> {

    public RequestCommentDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public RequestComment save(RequestComment c) throws AppException {
        String sql = "INSERT INTO request_comment (text, request_id, author_id, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getText());
            ps.setLong(2, c.getRequestId());
            ps.setLong(3, c.getAuthorId());
            setObjectForTimestamp(ps, 4, c.getCreatedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getLong(1));
                    return c;
                }
            }
            throw new AppException("Не удалось получить ID комментария");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения комментария: " + e.getMessage(), e);
        }
    }

    @Override
    public RequestComment findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM request_comment WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Комментарий ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска комментария: " + e.getMessage(), e);
        }
    }

    @Override
    public List<RequestComment> findAll() throws AppException {
        List<RequestComment> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM request_comment")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки комментариев: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(RequestComment c) throws AppException {
        String sql = "UPDATE request_comment SET text=?, request_id=?, author_id=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getText());
            ps.setLong(2, c.getRequestId());
            ps.setLong(3, c.getAuthorId());
            ps.setLong(4, c.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Комментарий ID=" + c.getId() + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления комментария: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM request_comment WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Комментарий ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления комментария: " + e.getMessage(), e);
        }
    }

    private RequestComment mapResultSet(ResultSet rs) throws SQLException {
        RequestComment c = new RequestComment();
        c.setId(rs.getLong("id"));
        c.setText(rs.getString("text"));
        c.setRequestId(rs.getLong("request_id"));
        c.setAuthorId(rs.getLong("author_id"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) c.setCreatedAt(createdAt.toLocalDateTime());
        return c;
    }
}