package com.example.HR.Connect.DAO;

import com.example.HR.Connect.database.DatabaseConnection;
import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Employee;
import com.example.HR.Connect.models.EmploymentType;
import com.example.HR.Connect.models.SalaryStatus;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
public class EmployeeDAOImpl implements EmployeeDAO {

    // نجلب اسم القسم واسم المدير مع كل موظف (JOIN)
    private static final String SELECT_BASE =
            "select e.*, d.name as department_name, m.name as manager_name " +
                    "from employees e " +
                    "left join departments d on d.id = e.department_id " +
                    "left join employees m on m.empid = e.manager_id ";

    private Connection conn() {
        return DatabaseConnection.getConnection();
    }

    // ⭐ INSERT
    @Override
    public int insert(Employee e) {
        String sql = "insert into employees (name, address, phoneNumber, matricule, hire_date, " +
                "job_title, employment_type, salary_status, termination_date, department_id, manager_id) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) returning empid";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, e);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("empid");
            }
        } catch (SQLException ex) {
            throw translate("Failed to insert employee", ex);
        }
    }

    // ⭐ READ ALL
    @Override
    public List<Employee> findAll() {
        List<Employee> list = new ArrayList<>();
        String sql = SELECT_BASE + "order by e.empid";

        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to read employees: " + ex.getMessage(), ex);
        }
        return list;
    }

    // ⭐ FIND BY ID
    @Override
    public Employee findById(int id) {
        String sql = SELECT_BASE + "where e.empid = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find employee: " + ex.getMessage(), ex);
        }
        return null;
    }

    // ⭐ SEARCH BY NAME (بحث جزئي)
    @Override
    public List<Employee> searchByName(String name) {
        List<Employee> list = new ArrayList<>();
        String sql = SELECT_BASE + "where e.name ilike ? order by e.empid";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to search employees: " + ex.getMessage(), ex);
        }
        return list;
    }

    // ⭐ UPDATE (كل الحقول)
    @Override
    public boolean update(int id, Employee e) {
        String sql = "update employees set name=?, address=?, phoneNumber=?, matricule=?, hire_date=?, " +
                "job_title=?, employment_type=?, salary_status=?, termination_date=?, " +
                "department_id=?, manager_id=? where empid=?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            fillStatement(ps, e);
            ps.setInt(12, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw translate("Failed to update employee", ex);
        }
    }

    // ⭐ DELETE
    @Override
    public boolean deleteById(int id) {
        String sql = "delete from employees where empid = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete employee: " + ex.getMessage(), ex);
        }
    }

    // تحويل أخطاء PostgreSQL إلى رسائل مفهومة (تظهر كـ 400)
    private RuntimeException translate(String action, SQLException ex) {
        String state = ex.getSQLState();
        if ("23505".equals(state)) {
            return new IllegalArgumentException("This matricule already exists");
        }
        if ("23503".equals(state)) {
            return new IllegalArgumentException("The department or the manager does not exist");
        }
        if ("23514".equals(state)) {
            return new IllegalArgumentException("Invalid data (check dates, manager or types)");
        }
        return new DataAccessException(action + ": " + ex.getMessage(), ex);
    }

    private void fillStatement(PreparedStatement ps, Employee e) throws SQLException {
        ps.setString(1, e.getName());
        ps.setString(2, e.getAddress());
        ps.setString(3, e.getPhoneNumber());
        ps.setString(4, e.getMatricule());
        ps.setDate(5, e.getHireDate() == null ? null : Date.valueOf(e.getHireDate()));
        ps.setString(6, e.getJobTitle());
        ps.setString(7, e.getEmploymentType().name());
        ps.setString(8, e.getSalaryStatus().name());
        ps.setDate(9, e.getTerminationDate() == null ? null : Date.valueOf(e.getTerminationDate()));

        if (e.getDepartmentId() == null) ps.setNull(10, Types.BIGINT);
        else ps.setLong(10, e.getDepartmentId());

        if (e.getManagerId() == null) ps.setNull(11, Types.INTEGER);
        else ps.setInt(11, e.getManagerId());
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Date hire = rs.getDate("hire_date");
        Date term = rs.getDate("termination_date");

        Employee e = new Employee(
                rs.getInt("empid"),
                rs.getString("name"),
                rs.getString("address"),
                rs.getString("phoneNumber"),
                rs.getString("matricule"),
                hire == null ? null : hire.toLocalDate(),
                rs.getString("job_title"),
                EmploymentType.valueOf(rs.getString("employment_type")),
                SalaryStatus.valueOf(rs.getString("salary_status")),
                term == null ? null : term.toLocalDate(),
                getLongOrNull(rs, "department_id"),
                getIntOrNull(rs, "manager_id")
        );
        e.setDepartmentName(rs.getString("department_name"));
        e.setManagerName(rs.getString("manager_name"));
        return e;
    }

    // القيم الفارغة (NULL) تحتاج معالجة خاصة لأن getLong يرجع 0 بدل null
    private Long getLongOrNull(ResultSet rs, String col) throws SQLException {
        long v = rs.getLong(col);
        return rs.wasNull() ? null : v;
    }

    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }
}