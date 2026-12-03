package com.example.HR.Connect.DAO;

import com.example.HR.Connect.database.DatabaseConnection;
import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.EmploymentType;
import com.example.HR.Connect.models.JobPosition;
import com.example.HR.Connect.models.JobStatus;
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
public class JobPositionDAOImpl implements JobPositionDAO {

    // نجلب اسم القسم والشركة والمدير مع كل منصب (JOIN)
    private static final String SELECT_BASE = "select j.*, d.name as department_name, c.name as company_name, m.name as manager_name, "
            +
            "(select count(*) from applications a where a.job_position_id = j.id and a.status = 'HIRED') as hired_count, "
            +
            "(select count(*) from applications a where a.job_position_id = j.id) as applications_count " +
            "from job_positions j " +
            "join departments d on d.id = j.department_id " +
            "join companies c on c.id = d.company_id " +
            "left join employees m on m.empid = j.hiring_manager_id ";

    private Connection conn() {
        return DatabaseConnection.getConnection();
    }

    // ⭐ INSERT
    @Override
    public Long insert(JobPosition p) {
        String sql = "insert into job_positions (title, department_id, location, employment_type, " +
                "headcount, status, hiring_manager_id, salary_min, salary_max, open_date, close_date) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) returning id";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong("id");
            }
        } catch (SQLException e) {
            throw translate("Failed to insert job position", e);
        }
    }

    // ⭐ READ ALL (الأحدث أولًا)
    @Override
    public List<JobPosition> findAll() {
        List<JobPosition> list = new ArrayList<>();
        String sql = SELECT_BASE + "order by j.id desc";

        try (PreparedStatement ps = conn().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read job positions: " + e.getMessage(), e);
        }
        return list;
    }

    // ⭐ FIND BY ID
    @Override
    public JobPosition findById(Long id) {
        String sql = SELECT_BASE + "where j.id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find job position: " + e.getMessage(), e);
        }
        return null;
    }

    // ⭐ UPDATE (كل الحقول)
    @Override
    public boolean update(Long id, JobPosition p) {
        String sql = "update job_positions set title=?, department_id=?, location=?, employment_type=?, " +
                "headcount=?, status=?, hiring_manager_id=?, salary_min=?, salary_max=?, " +
                "open_date=?, close_date=?, updated_at=CURRENT_TIMESTAMP where id=?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, p);
            ps.setLong(12, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw translate("Failed to update job position", e);
        }
    }

    // ⭐ تغيير الحالة فقط (زر Close / Reopen)
    @Override
    public boolean updateStatus(Long id, JobStatus status) {
        // عند الإغلاق نسجّل تاريخ الإغلاق الفعلي، وعند إعادة الفتح نمسحه
        String sql = (status == JobStatus.CLOSED)
                ? "update job_positions set status=?, close_date=GREATEST(open_date, CURRENT_DATE), " +
                        "updated_at=CURRENT_TIMESTAMP where id=?"
                : "update job_positions set status=?, close_date=NULL, " +
                        "updated_at=CURRENT_TIMESTAMP where id=?";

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
        String sql = "delete from job_positions where id = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "Cannot delete this position because it has applications. Delete them first.");
            }
            throw new DataAccessException("Failed to delete job position: " + e.getMessage(), e);
        }
    }

    // تحويل أخطاء PostgreSQL إلى رسائل مفهومة (تظهر كـ 400)
    private RuntimeException translate(String action, SQLException e) {
        String state = e.getSQLState();
        if ("23503".equals(state)) {
            return new IllegalArgumentException("The department or the hiring manager does not exist");
        }
        if ("23514".equals(state)) {
            return new IllegalArgumentException("Invalid data (check salary range, dates or headcount)");
        }
        return new DataAccessException(action + ": " + e.getMessage(), e);
    }

    private void fillStatement(PreparedStatement ps, JobPosition p) throws SQLException {
        ps.setString(1, p.getTitle());
        ps.setLong(2, p.getDepartmentId());
        ps.setString(3, p.getLocation());
        ps.setString(4, p.getEmploymentType().name());
        ps.setInt(5, p.getHeadcount());
        ps.setString(6, p.getStatus().name());

        if (p.getHiringManagerId() == null)
            ps.setNull(7, Types.INTEGER);
        else
            ps.setInt(7, p.getHiringManagerId());

        ps.setBigDecimal(8, p.getSalaryMin());
        ps.setBigDecimal(9, p.getSalaryMax());
        ps.setDate(10, Date.valueOf(p.getOpenDate()));
        ps.setDate(11, p.getCloseDate() == null ? null : Date.valueOf(p.getCloseDate()));
    }

    private JobPosition mapRow(ResultSet rs) throws SQLException {
        Date open = rs.getDate("open_date");
        Date close = rs.getDate("close_date");

        JobPosition p = new JobPosition(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getLong("department_id"),
                rs.getString("location"),
                EmploymentType.valueOf(rs.getString("employment_type")),
                rs.getInt("headcount"),
                JobStatus.valueOf(rs.getString("status")),
                getIntOrNull(rs, "hiring_manager_id"),
                rs.getBigDecimal("salary_min"),
                rs.getBigDecimal("salary_max"),
                open.toLocalDate(),
                close == null ? null : close.toLocalDate());

        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        p.setCreatedAt(created == null ? null : created.toLocalDateTime());
        p.setUpdatedAt(updated == null ? null : updated.toLocalDateTime());

        p.setDepartmentName(rs.getString("department_name"));
        p.setCompanyName(rs.getString("company_name"));
        p.setHiringManagerName(rs.getString("manager_name"));

        p.setHiredCount(rs.getInt("hired_count"));
        p.setApplicationsCount(rs.getInt("applications_count"));

        return p;
    }

    // getInt يرجع 0 للقيمة الفارغة، لذلك نستعمل wasNull
    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }
}