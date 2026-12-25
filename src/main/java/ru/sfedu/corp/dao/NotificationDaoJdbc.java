package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.Notification;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDaoJdbc extends AbstractJdbcDao<Notification> {

    public NotificationDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public Notification save(Notification n) throws AppException {
        String sql = "INSERT INTO notification (type, title, message, read, recipient_id, created_at, read_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setObjectForString(ps, 1, n.getType());
            setObjectForString(ps, 2, n.getTitle());
            setObjectForString(ps, 3, n.getMessage());
            setObjectForBoolean(ps, 4, n.getRead());
            ps.setLong(5, n.getRecipientId());
            setObjectForTimestamp(ps, 6, n.getCreatedAt());
            setObjectForTimestamp(ps, 7, n.getReadAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    n.setId(rs.getLong(1));
                    return n;
                }
            }
            throw new AppException("Не удалось получить ID уведомления");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения уведомления: " + e.getMessage(), e);
        }
    }

    @Override
    public Notification findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM notification WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Уведомление ID=" + id + " не найдено");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска уведомления: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Notification> findAll() throws AppException {
        List<Notification> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM notification")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки уведомлений: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Notification n) throws AppException {
        String sql = "UPDATE notification SET type=?, title=?, message=?, read=?, recipient_id=?, read_at=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setObjectForString(ps, 1, n.getType());
            setObjectForString(ps, 2, n.getTitle());
            setObjectForString(ps, 3, n.getMessage());
            setObjectForBoolean(ps, 4, n.getRead());
            ps.setLong(5, n.getRecipientId());
            setObjectForTimestamp(ps, 6, n.getReadAt());
            ps.setLong(7, n.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Уведомление ID=" + n.getId() + " не найдено");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления уведомления: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM notification WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Уведомление ID=" + id + " не найдено");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления уведомления: " + e.getMessage(), e);
        }
    }

    private Notification mapResultSet(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getLong("id"));
        n.setType(rs.getString("type"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setRead(rs.getBoolean("read"));
        n.setRecipientId(rs.getLong("recipient_id"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) n.setCreatedAt(createdAt.toLocalDateTime());
        Timestamp readAt = rs.getTimestamp("read_at");
        if (readAt != null) n.setReadAt(readAt.toLocalDateTime());
        return n;
    }
}