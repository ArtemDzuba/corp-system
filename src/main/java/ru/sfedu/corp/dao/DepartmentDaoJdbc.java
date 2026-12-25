package ru.sfedu.corp.dao;

import ru.sfedu.corp.beans.Department;
import ru.sfedu.corp.exception.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDaoJdbc extends AbstractJdbcDao<Department> {

    public DepartmentDaoJdbc(DatabaseConnection dbConnection) {
        super(dbConnection);
    }

    @Override
    public Department save(Department dept) throws AppException {
        String sql = "INSERT INTO department (name) VALUES (?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dept.getName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    dept.setId(rs.getLong(1));
                    return dept;
                }
            }
            throw new AppException("Не удалось получить ID после вставки отдела");
        } catch (SQLException e) {
            throw new AppException("Ошибка сохранения отдела: " + e.getMessage(), e);
        }
    }

    @Override
    public Department findById(Long id) throws AppException {
        String sql = "SELECT * FROM department WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
            throw new AppException("Отдел с ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка поиска отдела: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Department> findAll() throws AppException {
        List<Department> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM department")) {
            while (rs.next()) list.add(mapResultSet(rs));
            return list;
        } catch (SQLException e) {
            throw new AppException("Ошибка загрузки отделов: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Department dept) throws AppException {
        String sql = "UPDATE department SET name=? WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dept.getName());
            ps.setLong(2, dept.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Отдел ID=" + dept.getId() + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка обновления отдела: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(Long id) throws AppException {
        String sql = "DELETE FROM department WHERE id=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) throw new AppException("Отдел ID=" + id + " не найден");
        } catch (SQLException e) {
            throw new AppException("Ошибка удаления отдела: " + e.getMessage(), e);
        }
    }

    private Department mapResultSet(ResultSet rs) throws SQLException {
        Department d = new Department();
        d.setId(rs.getLong("id"));
        d.setName(rs.getString("name"));
        return d;
    }
}