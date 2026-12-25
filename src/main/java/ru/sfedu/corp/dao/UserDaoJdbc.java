package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.beans.UserRole;
import ru.sfedu.corp.beans.UserStatus;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDaoJdbc extends AbstractJdbcDao<User> {

    public UserDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public User save(User user) throws AppException {
        String sql = "INSERT INTO user_entity (login, password_hash, full_name, email, phone, birth_date, position, role, status, department_id, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getLogin());
            setObjectForString(ps, 2, user.getPasswordHash());
            setObjectForString(ps, 3, user.getFullName());
            setObjectForString(ps, 4, user.getEmail());
            setObjectForString(ps, 5, user.getPhone());
            setObjectForDate(ps, 6, user.getBirthDate());
            setObjectForString(ps, 7, user.getPosition());
            setObjectForEnum(ps, 8, user.getRole());
            setObjectForEnum(ps, 9, user.getStatus());
            setObjectForLong(ps, 10, user.getDepartmentId());
            setObjectForTimestamp(ps, 11, user.getCreatedAt());
            setObjectForTimestamp(ps, 12, user.getUpdatedAt());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                    log.info("UserDaoJdbc: Пользователь " + user.getLogin() + " сохранен с ID=" + user.getId());
                    return user;
                }
            }
            throw new AppException("Не удалось получить ID после вставки пользователя");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения пользователя в БД: " + e.getMessage(), e);
        }
    }

    @Override
    public User findById(Long id) throws AppException {
        String sql = "SELECT * FROM user_entity WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
            throw new AppException("Пользователь с ID=" + id + " не найден в БД");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска пользователя в БД: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() throws AppException {
        String sql = "SELECT * FROM user_entity";
        List<User> users = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            log.info("UserDaoJdbc: Загружено " + users.size() + " пользователей из БД");
            return users;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки всех пользователей из БД: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(User user) throws AppException {
        String sql = "UPDATE user_entity SET login=?, password_hash=?, full_name=?, email=?, phone=?, birth_date=?, position=?, role=?, status=?, department_id=?, updated_at=? WHERE id=?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getLogin());
            setObjectForString(ps, 2, user.getPasswordHash());
            setObjectForString(ps, 3, user.getFullName());
            setObjectForString(ps, 4, user.getEmail());
            setObjectForString(ps, 5, user.getPhone());
            setObjectForDate(ps, 6, user.getBirthDate());
            setObjectForString(ps, 7, user.getPosition());
            setObjectForEnum(ps, 8, user.getRole());
            setObjectForEnum(ps, 9, user.getStatus());
            setObjectForLong(ps, 10, user.getDepartmentId());
            setObjectForTimestamp(ps, 11, user.getUpdatedAt());
            ps.setLong(12, user.getId());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new AppException("Пользователь с ID=" + user.getId() + " не найден для обновления");
            }
            log.info("UserDaoJdbc: Пользователь ID=" + user.getId() + " обновлен");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления пользователя в БД: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        String sql = "DELETE FROM user_entity WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new AppException("Пользователь с ID=" + id + " не найден для удаления");
            }
            log.info("UserDaoJdbc: Пользователь ID=" + id + " удален");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления пользователя из БД: " + e.getMessage(), e);
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setLogin(rs.getString("login"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));

        Date birthDate = rs.getDate("birth_date");
        if (birthDate != null) {
            user.setBirthDate(birthDate.toLocalDate());
        }

        user.setPosition(rs.getString("position"));

        String roleStr = rs.getString("role");
        if (roleStr != null) user.setRole(UserRole.valueOf(roleStr));

        String statusStr = rs.getString("status");
        if (statusStr != null) user.setStatus(UserStatus.valueOf(statusStr));

        long deptId = rs.getLong("department_id");
        if (!rs.wasNull()) {
            user.setDepartmentId(deptId);
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) user.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) user.setUpdatedAt(updatedAt.toLocalDateTime());

        return user;
    }
}