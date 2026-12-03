package com.example.HR.Connect.DAO;

import com.example.HR.Connect.database.DatabaseConnection;
import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Application;
import com.example.HR.Connect.models.ApplicationStatus;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ApplicationDAOImpl implements ApplicationDAO {

    // نجلب اسم المرشح والمنصب والقسم والشركة (JOIN)
    private static final String SELECT_BASE =
            "select a.*, c.full_name as candidate_name, c.email as candidate_email, " +
                    "j.title as job_title, d.name as department_name, co.name as company_name " +
                    "from applications a " +
                    "join candidates c on c.id = a.candidate_id " +
                    "join job_positions j on j.id = a.job_position_id " +
                    "join departments d on d.id = j.department_id " +
                    "join companies co on co.id = d.company_id ";

    private Connection conn() {
        return DatabaseConnection.getConnection();
    }

    // ⭐ INSERT
    @Override
    public Long insert(Application a) {
        String sql = "insert into applications (candidate_id, job_position_id, status, applied_date, " +
                "expected_salary, interview_date, rating, notes) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?) returning id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, a.getCandidateId());
            ps.setLong(2, a.getJobPositionId());
            ps.setString(3, a.getStatus().name());
            ps.setDate(4, Date.valueOf(a.getAppliedDate()));
            ps.setBigDecimal(5, a.getExpectedSalary());
            ps.setDate(6, a.getInterviewDate() == null ? null : Date.valueOf(a.getInterviewDate()));
            if (a.getRating() == null) ps.setNull(7, Types.SMALLINT);
            else ps.setInt(7, a.getRating());
            ps.setString(8, a.getNotes());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong("id");
            }
        } catch (SQLException e) {
            throw translate("Failed to insert application", e);
        }
    }

    // ⭐ READ ALL (الأحدث أولًا)
    @Override
    public List<Application> findAll() {
        List<Application> list = new ArrayList<>();
        String sql = SELECT_BASE + "order by a.id desc";

        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read applications: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ FIND BY ID
    @Override
    public Application findById(Long id) {
        String sql = SELECT_BASE + "where a.id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find application: " + e.getMessage(), e);
        }
        return null;
    }

    // ⭐ UPDATE (لا يغيّر المرشح ولا المنصب)
    @Override
    public boolean update(Long id, Application a) {
        String sql = "update applications set status=?, applied_date=?, expected_salary=?, " +
                "interview_date=?, rating=?, notes=?, updated_at=CURRENT_TIMESTAMP where id=?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, a.getStatus().name());
            ps.setDate(2, Date.valueOf(a.getAppliedDate()));
            ps.setBigDecimal(3, a.getExpectedSalary());
            ps.setDate(4, a.getInterviewDate() == null ? null : Date.valueOf(a.getInterviewDate()));
            if (a.getRating() == null) ps.setNull(5, Types.SMALLINT);
            else ps.setInt(5, a.getRating());
            ps.setString(6, a.getNotes());
            ps.setLong(7, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw translate("Failed to update application", e);
        }
    }

    // ⭐ تغيير المرحلة فقط
    @Override
    public boolean updateStatus(Long id, ApplicationStatus status) {
        String sql = "update applications set status=?, updated_at=CURRENT_TIMESTAMP where id=?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to change status: " + e.getMessage(), e);
        }
    }

    // ⭐ DELETE
    @Override
    public boolean deleteById(Long id) {
        String sql = "delete from applications where id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete application: " + e.getMessage(), e);
        }
    }

    // ⭐ عدد من وُظّفوا في المنصب
    @Override
    public int countHired(Long jobPositionId) {
        String sql = "select count(*) from applications where job_position_id = ? and status = 'HIRED'";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, jobPositionId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count hired: " + e.getMessage(), e);
        }
    }

    // تحويل أخطاء PostgreSQL إلى رسائل مفهومة (تظهر كـ 400)
    private RuntimeException translate(String action, SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) {
            return new IllegalArgumentException("This candidate already applied to this position");
        }
        if ("23503".equals(state)) {
            return new IllegalArgumentException("The candidate or the position does not exist");
        }
        if ("23514".equals(state)) {
            return new IllegalArgumentException("Invalid data (check rating and salary)");
        }
        return new DataAccessException(action + ": " + e.getMessage(), e);
    }

    private Application mapRow(ResultSet rs) throws SQLException {
        Date applied = rs.getDate("applied_date");
        Date interview = rs.getDate("interview_date");
        int rating = rs.getInt("rating");
        Integer ratingValue = rs.wasNull() ? null : rating;

        Application a = new Application(
                rs.getLong("id"),
                rs.getLong("candidate_id"),
                rs.getLong("job_position_id"),
                ApplicationStatus.valueOf(rs.getString("status")),
                applied.toLocalDate(),
                rs.getBigDecimal("expected_salary"),
                interview == null ? null : interview.toLocalDate(),
                ratingValue,
                rs.getString("notes")
        );

        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        a.setCreatedAt(created == null ? null : created.toLocalDateTime());
        a.setUpdatedAt(updated == null ? null : updated.toLocalDateTime());

        a.setCandidateName(rs.getString("candidate_name"));
        a.setCandidateEmail(rs.getString("candidate_email"));
        a.setJobTitle(rs.getString("job_title"));
        a.setDepartmentName(rs.getString("department_name"));
        a.setCompanyName(rs.getString("company_name"));
        return a;
    }
}