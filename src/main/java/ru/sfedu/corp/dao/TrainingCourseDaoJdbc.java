package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.TrainingCourse;
import ru.sfedu.corp.beans.TrainingStatus;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainingCourseDaoJdbc extends AbstractJdbcDao<TrainingCourse> {

    public TrainingCourseDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public TrainingCourse save(TrainingCourse c) throws AppException {
        String sql = "INSERT INTO training_course (title, description, provider, start_date, end_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getTitle());
            setObjectForString(ps, 2, c.getDescription());
            setObjectForString(ps, 3, c.getProvider());
            setObjectForDate(ps, 4, c.getStartDate());
            setObjectForDate(ps, 5, c.getEndDate());
            setObjectForEnum(ps, 6, c.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getLong(1));
                    return c;
                }
            }
            throw new AppException("Не удалось получить ID курса");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения курса: " + e.getMessage(), e);
        }
    }

    @Override
    public TrainingCourse findById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM training_course WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Курс ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска курса: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TrainingCourse> findAll() throws AppException {
        List<TrainingCourse> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM training_course")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки курсов: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(TrainingCourse c) throws AppException {
        String sql = "UPDATE training_course SET title=?, description=?, provider=?, start_date=?, end_date=?, status=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getTitle());
            setObjectForString(ps, 2, c.getDescription());
            setObjectForString(ps, 3, c.getProvider());
            setObjectForDate(ps, 4, c.getStartDate());
            setObjectForDate(ps, 5, c.getEndDate());
            setObjectForEnum(ps, 6, c.getStatus());
            ps.setLong(7, c.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Курс ID=" + c.getId() + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления курса: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM training_course WHERE id=?")) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Курс ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления курса: " + e.getMessage(), e);
        }
    }

    private TrainingCourse mapResultSet(ResultSet rs) throws SQLException {
        TrainingCourse c = new TrainingCourse();
        c.setId(rs.getLong("id"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setProvider(rs.getString("provider"));
        Date startDate = rs.getDate("start_date");
        if (startDate != null) c.setStartDate(startDate.toLocalDate());
        Date endDate = rs.getDate("end_date");
        if (endDate != null) c.setEndDate(endDate.toLocalDate());
        String status = rs.getString("status");
        if (status != null) c.setStatus(TrainingStatus.valueOf(status));
        return c;
    }
}