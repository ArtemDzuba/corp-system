package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.Request;
import ru.sfedu.corp.beans.RequestStatus;
import ru.sfedu.corp.beans.RequestType;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDaoJdbc extends AbstractJdbcDao<Request> {

    public RequestDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public Request save(Request r) throws AppException {
        String sql = "INSERT INTO request (type, status, title, description, author_id, start_date, end_date, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setObjectForEnum(ps, 1, r.getType());
            setObjectForEnum(ps, 2, r.getStatus());
            ps.setString(3, r.getTitle());
            setObjectForString(ps, 4, r.getDescription());
            ps.setLong(5, r.getAuthorId());
            setObjectForDate(ps, 6, r.getStartDate());
            setObjectForDate(ps, 7, r.getEndDate());
            setObjectForTimestamp(ps, 8, r.getCreatedAt());
            setObjectForTimestamp(ps, 9, r.getUpdatedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    r.setId(rs.getLong(1));
                    return r;
                }
            }
            throw new AppException("Не удалось получить ID заявки");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public Request findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM request WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Заявка ID=" + id + " не найдена");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Request> findAll() throws AppException {
        List<Request> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM request")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки заявок: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Request r) throws AppException {
        String sql = "UPDATE request SET type=?, status=?, title=?, description=?, author_id=?, start_date=?, end_date=?, updated_at=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setObjectForEnum(ps, 1, r.getType());
            setObjectForEnum(ps, 2, r.getStatus());
            ps.setString(3, r.getTitle());
            setObjectForString(ps, 4, r.getDescription());
            ps.setLong(5, r.getAuthorId());
            setObjectForDate(ps, 6, r.getStartDate());
            setObjectForDate(ps, 7, r.getEndDate());
            setObjectForTimestamp(ps, 8, r.getUpdatedAt());
            ps.setLong(9, r.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Заявка ID=" + r.getId() + " не найдена");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM request WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Заявка ID=" + id + " не найдена");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления заявки: " + e.getMessage(), e);
        }
    }

    private Request mapResultSet(ResultSet rs) throws SQLException {
        Request r = new Request();
        r.setId(rs.getLong("id"));
        String type = rs.getString("type");
        if (type != null) r.setType(RequestType.valueOf(type));
        String status = rs.getString("status");
        if (status != null) r.setStatus(RequestStatus.valueOf(status));
        r.setTitle(rs.getString("title"));
        r.setDescription(rs.getString("description"));
        r.setAuthorId(rs.getLong("author_id"));
        Date startDate = rs.getDate("start_date");
        if (startDate != null) r.setStartDate(startDate.toLocalDate());
        Date endDate = rs.getDate("end_date");
        if (endDate != null) r.setEndDate(endDate.toLocalDate());
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) r.setCreatedAt(createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) r.setUpdatedAt(updatedAt.toLocalDateTime());
        return r;
    }
}