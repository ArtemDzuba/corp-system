package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.Equipment;
import ru.sfedu.corp.beans.EquipmentStatus;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDaoJdbc extends AbstractJdbcDao<Equipment> {

    public EquipmentDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public Equipment save(Equipment e) throws AppException {
        String sql = "INSERT INTO equipment (inventory_number, name, type, status, assigned_to_id, assigned_at, confirmed_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setObjectForString(ps, 1, e.getInventoryNumber());
            ps.setString(2, e.getName());
            setObjectForString(ps, 3, e.getType());
            setObjectForEnum(ps, 4, e.getStatus());
            setObjectForLong(ps, 5, e.getAssignedToId());
            setObjectForTimestamp(ps, 6, e.getAssignedAt());
            setObjectForTimestamp(ps, 7, e.getConfirmedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getLong(1));
                    return e;
                }
            }
            throw new AppException("Не удалось получить ID оборудования");
        } catch (SQLException ex) {
            throw new AppException("Ошибка сохранения оборудования: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Equipment findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM equipment WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Оборудование ID=" + id + " не найдено");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска оборудования: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Equipment> findAll() throws AppException {
        List<Equipment> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM equipment")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки оборудования: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Equipment e) throws AppException {
        String sql = "UPDATE equipment SET inventory_number=?, name=?, type=?, status=?, assigned_to_id=?, assigned_at=?, confirmed_at=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setObjectForString(ps, 1, e.getInventoryNumber());
            ps.setString(2, e.getName());
            setObjectForString(ps, 3, e.getType());
            setObjectForEnum(ps, 4, e.getStatus());
            setObjectForLong(ps, 5, e.getAssignedToId());
            setObjectForTimestamp(ps, 6, e.getAssignedAt());
            setObjectForTimestamp(ps, 7, e.getConfirmedAt());
            ps.setLong(8, e.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Оборудование ID=" + e.getId() + " не найдено");
        } catch (SQLException ex) {
            throw new AppException("Ошибка обновления оборудования: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM equipment WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Оборудование ID=" + id + " не найдено");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления оборудования: " + e.getMessage(), e);
        }
    }

    private Equipment mapResultSet(ResultSet rs) throws SQLException {
        Equipment e = new Equipment();
        e.setId(rs.getLong("id"));
        e.setInventoryNumber(rs.getString("inventory_number"));
        e.setName(rs.getString("name"));
        e.setType(rs.getString("type"));
        String status = rs.getString("status");
        if (status != null) e.setStatus(EquipmentStatus.valueOf(status));
        long assignedToId = rs.getLong("assigned_to_id");
        if (!rs.wasNull()) e.setAssignedToId(assignedToId);
        Timestamp assignedAt = rs.getTimestamp("assigned_at");
        if (assignedAt != null) e.setAssignedAt(assignedAt.toLocalDateTime());
        Timestamp confirmedAt = rs.getTimestamp("confirmed_at");
        if (confirmedAt != null) e.setConfirmedAt(confirmedAt.toLocalDateTime());
        return e;
    }
}