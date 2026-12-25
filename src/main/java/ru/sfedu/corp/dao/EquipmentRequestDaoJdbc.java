package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.EquipmentRequest;
import ru.sfedu.corp.beans.EquipmentRequestKind;
import ru.sfedu.corp.beans.EquipmentRequestStatus;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipmentRequestDaoJdbc extends AbstractJdbcDao<EquipmentRequest> {

    public EquipmentRequestDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public EquipmentRequest save(EquipmentRequest r) throws AppException {
        String sql = "INSERT INTO equipment_request (kind, description, status, equipment_id, author_id, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setObjectForEnum(ps, 1, r.getKind());
            setObjectForString(ps, 2, r.getDescription());
            setObjectForEnum(ps, 3, r.getStatus());
            setObjectForLong(ps, 4, r.getEquipmentId());
            ps.setLong(5, r.getAuthorId());
            setObjectForTimestamp(ps, 6, r.getCreatedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    r.setId(rs.getLong(1));
                    return r;
                }
            }
            throw new AppException("Не удалось получить ID заявки на оборудование");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public EquipmentRequest findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM equipment_request WHERE id=?")) {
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
    public List<EquipmentRequest> findAll() throws AppException {
        List<EquipmentRequest> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM equipment_request")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки заявок: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(EquipmentRequest r) throws AppException {
        String sql = "UPDATE equipment_request SET kind=?, description=?, status=?, equipment_id=?, author_id=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setObjectForEnum(ps, 1, r.getKind());
            setObjectForString(ps, 2, r.getDescription());
            setObjectForEnum(ps, 3, r.getStatus());
            setObjectForLong(ps, 4, r.getEquipmentId());
            ps.setLong(5, r.getAuthorId());
            ps.setLong(6, r.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Заявка ID=" + r.getId() + " не найдена");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM equipment_request WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Заявка ID=" + id + " не найдена");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления заявки: " + e.getMessage(), e);
        }
    }

    private EquipmentRequest mapResultSet(ResultSet rs) throws SQLException {
        EquipmentRequest r = new EquipmentRequest();
        r.setId(rs.getLong("id"));
        String kind = rs.getString("kind");
        if (kind != null) r.setKind(EquipmentRequestKind.valueOf(kind));
        r.setDescription(rs.getString("description"));
        String status = rs.getString("status");
        if (status != null) r.setStatus(EquipmentRequestStatus.valueOf(status));
        long equipmentId = rs.getLong("equipment_id");
        if (!rs.wasNull()) r.setEquipmentId(equipmentId);
        r.setAuthorId(rs.getLong("author_id"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) r.setCreatedAt(createdAt.toLocalDateTime());
        return r;
    }
}