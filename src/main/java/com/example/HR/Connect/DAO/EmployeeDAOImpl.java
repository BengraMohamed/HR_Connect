//Notes
//EmployeeDAOImpl (التنفيذ / Implementation): الكود الحقيقي الذي ينفّذ ذلك فعلاً بـ SQL.
//فاسم EmployeeDAOImpl معناه: «التنفيذ الفعلي لواجهة EmployeeDAO».
//@Override : يقول للمترجم: «هذه الدالة موجودة في الواجهة  ، وأنا أنفّذها هنا
//PreparedStatement is a SQL command ,
  //أمر SQL جاهز فيه فراغات تملؤها لاحقاً بالقيم
//PreparedStatement is  a solution for sql injection

//---------------------------------------------------------------------

package com.example.HR.Connect.DAO;

import com.example.HR.Connect.database.DatabaseConnection;
import com.example.HR.Connect.exception.DataAccessException;
import com.example.HR.Connect.models.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository

public class EmployeeDAOImpl implements EmployeeDAO {

    private static final String TABLE = "employees";

    private Connection conn() {
        return DatabaseConnection.getConnection();
    }

//    ⭐ INSERTING
    @Override
    public void insertRow(String name, String address, String phoneNumber) {
//      SQL CMD :
        String sql = "insert into " + TABLE + " (name, address, phoneNumber) values (?, ?, ?)";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, phoneNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert employee: " + e.getMessage(), e);        }
    }


    //    ⭐ READING
    @Override
    public List<Employee> readData() {
        List<Employee> employees = new ArrayList<>();
        String sql = "select * from " + TABLE + " order by empid";

        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                employees.add(mapRowToEmployee(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to read employees", e);
        }
        return employees;
    }


    //    ⭐ SEARCH BY ID
    @Override
    public Employee searchById(int id) {
        String sql = "select * from " + TABLE + " where empid = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToEmployee(rs);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search employee by id", e);
        }
        return null;
    }


    //    ⭐ SEARCH BY NAME
    @Override
    public List<Employee> searchByName(String name) {
        List<Employee> employees = new ArrayList<>();
        String sql = "select * from " + TABLE + " where name = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRowToEmployee(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search employees by name", e);
        }
        return employees;
    }


    //    ⭐ UPDATE NAME BY ID
    @Override
    public boolean updateNameById(int id, String newName) {
        String sql = "update " + TABLE + " set name = ? where empid = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update employee", e);
        }
    }


    //    ⭐ DELETE ROW BY ID
    @Override
    public boolean deleteRowById(int id) {
        String sql = "delete from " + TABLE + " where empid = ?";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete employee", e);
        }
    }

    private Employee mapRowToEmployee(ResultSet rs) throws SQLException {
        return new Employee(
                rs.getInt("empid"),
                rs.getString("name"),
                rs.getString("address"),
                rs.getString("phoneNumber")
        );
    }
}