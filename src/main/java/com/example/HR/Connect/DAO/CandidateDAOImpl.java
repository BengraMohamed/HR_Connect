package com.example.HR.Connect.DAO;

import com.example.HR.Connect.database.DatabaseConnection;
import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Candidate;
import com.example.HR.Connect.models.CandidateSource;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CandidateDAOImpl implements CandidateDAO {

    // نجلب عدد طلبات كل مرشح مع الاستعلام
    private static final String SELECT_BASE =
            "select c.*, " +
                    "(select count(*) from applications a where a.candidate_id = c.id) as applications_count " +
                    "from candidates c ";

    private Connection conn() {
        return DatabaseConnection.getConnection();
    }

    // ⭐ INSERT
    @Override
    public Long insert(Candidate c) {
        String sql = "insert into candidates (full_name, email, phone, city, current_job_title, " +
                "years_experience, source, resume_url, linkedin_url, notes) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) returning id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, c);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong("id");
            }
        } catch (SQLException e) {
            throw translate("Failed to insert candidate", e);
        }
    }

    // ⭐ READ ALL (الأحدث أولًا)
    @Override
    public List<Candidate> findAll() {
        List<Candidate> list = new ArrayList<>();
        String sql = SELECT_BASE + "order by c.id desc";

        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read candidates: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ FIND BY ID
    @Override
    public Candidate findById(Long id) {
        String sql = SELECT_BASE + "where c.id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find candidate: " + e.getMessage(), e);
        }
        return null;
    }

    // ⭐ UPDATE
    @Override
    public boolean update(Long id, Candidate c) {
        String sql = "update candidates set full_name=?, email=?, phone=?, city=?, current_job_title=?, " +
                "years_experience=?, source=?, resume_url=?, linkedin_url=?, notes=?, " +
                "updated_at=CURRENT_TIMESTAMP where id=?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, c);
            ps.setLong(11, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw translate("Failed to update candidate", e);
        }
    }

    // ⭐ DELETE (طلبات المرشح تُحذف معه تلقائيًا)
    @Override
    public boolean deleteById(Long id) {
        String sql = "delete from candidates where id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete candidate: " + e.getMessage(), e);
        }
    }

    private RuntimeException translate(String action, SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) {
            return new IllegalArgumentException("A candidate with this email already exists");
        }
        if ("23514".equals(state)) {
            return new IllegalArgumentException("Invalid data (check years of experience)");
        }
        return new DataAccessException(action + ": " + e.getMessage(), e);
    }

    private void fillStatement(PreparedStatement ps, Candidate c) throws SQLException {
        ps.setString(1, c.getFullName());
        ps.setString(2, c.getEmail());
        ps.setString(3, c.getPhone());
        ps.setString(4, c.getCity());
        ps.setString(5, c.getCurrentJobTitle());

        if (c.getYearsExperience() == null) ps.setNull(6, Types.INTEGER);
        else ps.setInt(6, c.getYearsExperience());

        ps.setString(7, c.getSource().name());
        ps.setString(8, c.getResumeUrl());
        ps.setString(9, c.getLinkedinUrl());
        ps.setString(10, c.getNotes());
    }

    private Candidate mapRow(ResultSet rs) throws SQLException {
        int years = rs.getInt("years_experience");
        Integer yearsExperience = rs.wasNull() ? null : years;

        Candidate c = new Candidate(
                rs.getLong("id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("city"),
                rs.getString("current_job_title"),
                yearsExperience,
                CandidateSource.valueOf(rs.getString("source")),
                rs.getString("resume_url"),
                rs.getString("linkedin_url"),
                rs.getString("notes")
        );

        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        c.setCreatedAt(created == null ? null : created.toLocalDateTime());
        c.setUpdatedAt(updated == null ? null : updated.toLocalDateTime());
        c.setApplicationsCount(rs.getInt("applications_count"));
        return c;
    }
}