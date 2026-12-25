package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.EnrollmentStatus;
import ru.sfedu.corp.beans.TrainingEnrollment;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainingEnrollmentDaoJdbc extends AbstractJdbcDao<TrainingEnrollment> {

    public TrainingEnrollmentDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public TrainingEnrollment save(TrainingEnrollment e) throws AppException {
        String sql = "INSERT INTO training_enrollment (status, user_id, course_id, enrolled_at, completed_at, certificate_number) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setObjectForEnum(ps, 1, e.getStatus());
            ps.setLong(2, e.getUserId());
            ps.setLong(3, e.getCourseId());
            setObjectForTimestamp(ps, 4, e.getEnrolledAt());
            setObjectForTimestamp(ps, 5, e.getCompletedAt());
            setObjectForString(ps, 6, e.getCertificateNumber());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getLong(1));
                    return e;
                }
            }
            throw new AppException("Не удалось получить ID записи на курс");
        } catch (SQLException ex) {
            throw new AppException("Ошибка сохранения записи: " + ex.getMessage(), ex);
        }
    }

    @Override
    public TrainingEnrollment findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM training_enrollment WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Запись ID=" + id + " не найдена");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска записи: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TrainingEnrollment> findAll() throws AppException {
        List<TrainingEnrollment> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM training_enrollment")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки записей: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(TrainingEnrollment e) throws AppException {
        String sql = "UPDATE training_enrollment SET status=?, user_id=?, course_id=?, enrolled_at=?, completed_at=?, certificate_number=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setObjectForEnum(ps, 1, e.getStatus());
            ps.setLong(2, e.getUserId());
            ps.setLong(3, e.getCourseId());
            setObjectForTimestamp(ps, 4, e.getEnrolledAt());
            setObjectForTimestamp(ps, 5, e.getCompletedAt());
            setObjectForString(ps, 6, e.getCertificateNumber());
            ps.setLong(7, e.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Запись ID=" + e.getId() + " не найдена");
        } catch (SQLException ex) {
            throw new AppException("Ошибка обновления записи: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM training_enrollment WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Запись ID=" + id + " не найдена");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления записи: " + e.getMessage(), e);
        }
    }

    private TrainingEnrollment mapResultSet(ResultSet rs) throws SQLException {
        TrainingEnrollment e = new TrainingEnrollment();
        e.setId(rs.getLong("id"));
        String status = rs.getString("status");
        if (status != null) e.setStatus(EnrollmentStatus.valueOf(status));
        e.setUserId(rs.getLong("user_id"));
        e.setCourseId(rs.getLong("course_id"));
        Timestamp enrolledAt = rs.getTimestamp("enrolled_at");
        if (enrolledAt != null) e.setEnrolledAt(enrolledAt.toLocalDateTime());
        Timestamp completedAt = rs.getTimestamp("completed_at");
        if (completedAt != null) e.setCompletedAt(completedAt.toLocalDateTime());
        e.setCertificateNumber(rs.getString("certificate_number"));
        return e;
    }
}