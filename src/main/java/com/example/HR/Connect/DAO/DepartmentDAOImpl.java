package com.example.HR.Connect.DAO;

import com.example.HR.Connect.database.DatabaseConnection;
import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Department;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DepartmentDAOImpl implements DepartmentDAO {

    private static final String TABLE = "departments";

    private Connection conn() {
        return DatabaseConnection.getConnection();
    }

    // ⭐ INSERT
    @Override
    public Long insert(Department d) {
        String sql = "insert into " + TABLE +
                " (name, code, description, company_id, active) values (?, ?, ?, ?, ?) returning id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, d);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong("id");
            }
        } catch (SQLException e) {
            throw translate("Failed to insert department", e);
        }
    }

    // ⭐ READ ALL
    @Override
    public List<Department> findAll() {
        List<Department> list = new ArrayList<>();
        String sql = "select * from " + TABLE + " order by id";

        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read departments: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ FIND BY ID
    @Override
    public Department findById(Long id) {
        String sql = "select * from " + TABLE + " where id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find department: " + e.getMessage(), e);
        }
        return null;
    }

    // ⭐ FIND BY COMPANY
    @Override
    public List<Department> findByCompanyId(Long companyId) {
        List<Department> list = new ArrayList<>();
        String sql = "select * from " + TABLE + " where company_id = ? order by id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read departments by company: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ SEARCH BY NAME
    @Override
    public List<Department> searchByName(String name) {
        List<Department> list = new ArrayList<>();
        String sql = "select * from " + TABLE + " where name ilike ? order by id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search departments: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ UPDATE (يحدّث updated_at تلقائيًا)
    @Override
    public boolean update(Long id, Department d) {
        String sql = "update " + TABLE +
                " set name=?, code=?, description=?, company_id=?, active=?, " +
                "updated_at=CURRENT_TIMESTAMP where id=?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, d);
            ps.setLong(6, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw translate("Failed to update department", e);
        }
    }

    // ⭐ DELETE
    // ⭐ DELETE
    @Override
    public boolean deleteById(Long id) {
        String sql = "delete from " + TABLE + " where id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Cannot delete this department because it still has job positions. Delete them first.");
            }
            throw new DataAccessException("Failed to delete department: " + e.getMessage(), e);
        }
    }

    // تحويل أخطاء PostgreSQL إلى رسائل مفهومة (تظهر كـ 400)
    private RuntimeException translate(String action, SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) {   // تكرار في UNIQUE
            return new IllegalArgumentException(
                    "This company already has a department with the same name or code");
        }
        if ("23503".equals(state)) {   // شركة غير موجودة
            return new IllegalArgumentException("The company does not exist");
        }
        return new DataAccessException(action + ": " + e.getMessage(), e);
    }

    private void fillStatement(PreparedStatement ps, Department d) throws SQLException {
        ps.setString(1, d.getName());
        ps.setString(2, d.getCode());
        ps.setString(3, d.getDescription());
        ps.setLong(4, d.getCompanyId());
        ps.setBoolean(5, d.getActive() == null || d.getActive());
    }

    private Department mapRow(ResultSet rs) throws SQLException {
        Department d = new Department(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("code"),
                rs.getString("description"),
                rs.getLong("company_id"),
                rs.getBoolean("active")
        );
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        d.setCreatedAt(created == null ? null : created.toLocalDateTime());
        d.setUpdatedAt(updated == null ? null : updated.toLocalDateTime());
        return d;
    }
}