package com.example.HR.Connect.DAO;

import com.example.HR.Connect.database.DatabaseConnection;
import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Company;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CompanyDAOImpl implements CompanyDAO {

    private static final String TABLE = "companies";

    private Connection conn() {
        return DatabaseConnection.getConnection();
    }

    // ⭐ INSERT
    @Override
    public Long insert(Company c) {
        String sql = "insert into " + TABLE +
                " (name, code, tax_id, country, address, phone, email, website, founded_date, active)" +
                " values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) returning id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, c);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong("id");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert company: " + e.getMessage(), e);
        }
    }

    // ⭐ READ ALL
    @Override
    public List<Company> findAll() {
        List<Company> list = new ArrayList<>();
        String sql = "select * from " + TABLE + " order by id";

        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read companies: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ FIND BY ID
    @Override
    public Company findById(Long id) {
        String sql = "select * from " + TABLE + " where id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find company: " + e.getMessage(), e);
        }
        return null;
    }

    // ⭐ SEARCH BY NAME (بحث جزئي)
    @Override
    public List<Company> searchByName(String name) {
        List<Company> list = new ArrayList<>();
        String sql = "select * from " + TABLE + " where name ilike ? order by id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search companies: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ UPDATE (كل الحقول)
    @Override
    public boolean update(Long id, Company c) {
        String sql = "update " + TABLE + " set name=?, code=?, tax_id=?, country=?, address=?, " +
                "phone=?, email=?, website=?, founded_date=?, active=? where id=?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, c);
            ps.setLong(11, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update company: " + e.getMessage(), e);
        }
    }

    // ⭐ DELETE
    @Override
    public boolean deleteById(Long id) {
        String sql = "delete from " + TABLE + " where id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete company: " + e.getMessage(), e);
        }
    }

    // تعبئة الـ 10 قيم (تُستخدم في insert و update)
    private void fillStatement(PreparedStatement ps, Company c) throws SQLException {
        ps.setString(1, c.getName());
        ps.setString(2, c.getCode());
        ps.setString(3, c.getTaxId());
        ps.setString(4, c.getCountry());
        ps.setString(5, c.getAddress());
        ps.setString(6, c.getPhone());
        ps.setString(7, c.getEmail());
        ps.setString(8, c.getWebsite());
        ps.setDate(9, c.getFoundedDate() == null ? null : Date.valueOf(c.getFoundedDate()));
        ps.setBoolean(10, c.getActive() == null || c.getActive());
    }

    // تحويل صف من القاعدة إلى كائن Company
    private Company mapRow(ResultSet rs) throws SQLException {
        Date founded = rs.getDate("founded_date");
        LocalDate foundedDate = founded == null ? null : founded.toLocalDate();

        return new Company(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("code"),
                rs.getString("tax_id"),
                rs.getString("country"),
                rs.getString("address"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("website"),
                foundedDate,
                rs.getBoolean("active")
        );
    }
}