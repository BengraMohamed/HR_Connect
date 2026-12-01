package com.example.HR.Connect.service;

import com.example.HR.Connect.DAO.CompanyDAO;
import com.example.HR.Connect.DAO.DepartmentDAO;
import com.example.HR.Connect.models.Department;
import com.example.HR.Connect.models.DepartmentRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentDAO departmentDAO;
    private final CompanyDAO companyDAO;

    public DepartmentService(DepartmentDAO departmentDAO, CompanyDAO companyDAO) {
        this.departmentDAO = departmentDAO;
        this.companyDAO = companyDAO;
    }

    public List<Department> getAll() {
        return departmentDAO.findAll();
    }

    public Department getById(Long id) {
        return departmentDAO.findById(id);
    }

    public List<Department> getByCompany(Long companyId) {
        return departmentDAO.findByCompanyId(companyId);
    }

    public List<Department> searchByName(String name) {
        requireNotBlank(name, "Name");
        return departmentDAO.searchByName(name.trim());
    }

    public Department create(DepartmentRequest req) {
        validate(req);
        Department d = toDepartment(req);
        Long newId = departmentDAO.insert(d);
        d.setId(newId);
        return d;
    }

    public boolean update(Long id, DepartmentRequest req) {
        validate(req);
        return departmentDAO.update(id, toDepartment(req));
    }

    public boolean delete(Long id) {
        return departmentDAO.deleteById(id);
    }

    // تحويل Request إلى Department
    private Department toDepartment(DepartmentRequest r) {
        return new Department(
                null,
                r.getName().trim(),
                r.getCode().trim(),
                r.getDescription(),
                r.getCompanyId(),
                r.getActive() == null ? Boolean.TRUE : r.getActive()
        );
    }

    private void validate(DepartmentRequest r) {
        if (r == null) throw new IllegalArgumentException("Department data is required");
        requireNotBlank(r.getName(), "Name");
        requireNotBlank(r.getCode(), "Code");
        if (r.getCompanyId() == null) {
            throw new IllegalArgumentException("Company id is required");
        }
        if (companyDAO.findById(r.getCompanyId()) == null) {
            throw new IllegalArgumentException("No company with id " + r.getCompanyId());
        }
    }

    private void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }
}