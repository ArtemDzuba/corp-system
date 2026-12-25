package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentStatus;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DocumentDaoJdbc extends AbstractJdbcDao<Document> {

    public DocumentDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public Document save(Document doc) throws AppException {
        String sql = "INSERT INTO document (title, type, status, template, archived, file_url, owner_id, created_by_id, comment, signature, signed_at, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, doc.getTitle());
            setObjectForString(ps, 2, doc.getType());
            setObjectForEnum(ps, 3, doc.getStatus());
            setObjectForBoolean(ps, 4, doc.getTemplate());
            setObjectForBoolean(ps, 5, doc.getArchived());
            setObjectForString(ps, 6, doc.getFileUrl());
            setObjectForLong(ps, 7, doc.getOwnerId());
            setObjectForLong(ps, 8, doc.getCreatedById());
            setObjectForString(ps, 9, doc.getComment());
            setObjectForString(ps, 10, doc.getSignature());
            setObjectForTimestamp(ps, 11, doc.getSignedAt());
            setObjectForTimestamp(ps, 12, doc.getCreatedAt());
            setObjectForTimestamp(ps, 13, doc.getUpdatedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    doc.setId(rs.getLong(1));
                    return doc;
                }
            }
            throw new AppException("Не удалось получить ID документа");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения документа: " + e.getMessage(), e);
        }
    }

    @Override
    public Document findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM document WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Документ ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска документа: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Document> findAll() throws AppException {
        List<Document> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM document")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки документов: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Document doc) throws AppException {
        String sql = "UPDATE document SET title=?, type=?, status=?, template=?, archived=?, file_url=?, owner_id=?, created_by_id=?, comment=?, signature=?, signed_at=?, updated_at=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doc.getTitle());
            setObjectForString(ps, 2, doc.getType());
            setObjectForEnum(ps, 3, doc.getStatus());
            setObjectForBoolean(ps, 4, doc.getTemplate());
            setObjectForBoolean(ps, 5, doc.getArchived());
            setObjectForString(ps, 6, doc.getFileUrl());
            setObjectForLong(ps, 7, doc.getOwnerId());
            setObjectForLong(ps, 8, doc.getCreatedById());
            setObjectForString(ps, 9, doc.getComment());
            setObjectForString(ps, 10, doc.getSignature());
            setObjectForTimestamp(ps, 11, doc.getSignedAt());
            setObjectForTimestamp(ps, 12, doc.getUpdatedAt());
            ps.setLong(13, doc.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Документ ID=" + doc.getId() + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления документа: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM document WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Документ ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления документа: " + e.getMessage(), e);
        }
    }

    private Document mapResultSet(ResultSet rs) throws SQLException {
        Document d = new Document();
        d.setId(rs.getLong("id"));
        d.setTitle(rs.getString("title"));
        d.setType(rs.getString("type"));
        String status = rs.getString("status");
        if (status != null) d.setStatus(DocumentStatus.valueOf(status));
        d.setTemplate(rs.getBoolean("template"));
        d.setArchived(rs.getBoolean("archived"));
        d.setFileUrl(rs.getString("file_url"));
        long ownerId = rs.getLong("owner_id");
        if (!rs.wasNull()) d.setOwnerId(ownerId);
        long createdById = rs.getLong("created_by_id");
        if (!rs.wasNull()) d.setCreatedById(createdById);
        d.setComment(rs.getString("comment"));
        d.setSignature(rs.getString("signature"));
        Timestamp signedAt = rs.getTimestamp("signed_at");
        if (signedAt != null) d.setSignedAt(signedAt.toLocalDateTime());
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) d.setCreatedAt(createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) d.setUpdatedAt(updatedAt.toLocalDateTime());
        return d;
    }
}