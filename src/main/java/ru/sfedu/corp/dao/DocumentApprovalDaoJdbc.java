package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.ApprovalStatus;
import ru.sfedu.corp.beans.DocumentApproval;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DocumentApprovalDaoJdbc extends AbstractJdbcDao<DocumentApproval> {

    public DocumentApprovalDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public DocumentApproval save(DocumentApproval a) throws AppException {
        String sql = "INSERT INTO document_approval (order_index, status, document_id, approver_id, comment, decided_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setObjectForLong(ps, 1, a.getOrderIndex());
            setObjectForEnum(ps, 2, a.getStatus());
            ps.setLong(3, a.getDocumentId());
            setObjectForLong(ps, 4, a.getApproverId());
            setObjectForString(ps, 5, a.getComment());
            setObjectForTimestamp(ps, 6, a.getDecidedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getLong(1));
                    return a;
                }
            }
            throw new AppException("Не удалось получить ID этапа согласования");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения этапа: " + e.getMessage(), e);
        }
    }

    @Override
    public DocumentApproval findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM document_approval WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Этап ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска этапа: " + e.getMessage(), e);
        }
    }

    @Override
    public List<DocumentApproval> findAll() throws AppException {
        List<DocumentApproval> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM document_approval")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки этапов: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(DocumentApproval a) throws AppException {
        String sql = "UPDATE document_approval SET order_index=?, status=?, document_id=?, approver_id=?, comment=?, decided_at=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setObjectForLong(ps, 1, a.getOrderIndex());
            setObjectForEnum(ps, 2, a.getStatus());
            ps.setLong(3, a.getDocumentId());
            setObjectForLong(ps, 4, a.getApproverId());
            setObjectForString(ps, 5, a.getComment());
            setObjectForTimestamp(ps, 6, a.getDecidedAt());
            ps.setLong(7, a.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Этап ID=" + a.getId() + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления этапа: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM document_approval WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Этап ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления этапа: " + e.getMessage(), e);
        }
    }

    private DocumentApproval mapResultSet(ResultSet rs) throws SQLException {
        DocumentApproval a = new DocumentApproval();
        a.setId(rs.getLong("id"));
        long orderIndex = rs.getLong("order_index");
        if (!rs.wasNull()) a.setOrderIndex(orderIndex);
        String status = rs.getString("status");
        if (status != null) a.setStatus(ApprovalStatus.valueOf(status));
        a.setDocumentId(rs.getLong("document_id"));
        long approverId = rs.getLong("approver_id");
        if (!rs.wasNull()) a.setApproverId(approverId);
        a.setComment(rs.getString("comment"));
        Timestamp decidedAt = rs.getTimestamp("decided_at");
        if (decidedAt != null) a.setDecidedAt(decidedAt.toLocalDateTime());
        return a;
    }
}