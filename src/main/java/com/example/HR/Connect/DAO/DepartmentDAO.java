package com.example.HR.Connect.DAO;

import com.example.HR.Connect.models.Department;
import java.util.List;

public interface DepartmentDAO {
    Long insert(Department department);          // يرجع الرقم الجديد
    List<Department> findAll();
    Department findById(Long id);
    List<Department> findByCompanyId(Long companyId);
    List<Department> searchByName(String name);
    boolean update(Long id, Department department);
    boolean deleteById(Long id);
}