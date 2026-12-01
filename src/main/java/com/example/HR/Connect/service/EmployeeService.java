package com.example.HR.Connect.service;

import com.example.HR.Connect.DAO.DepartmentDAO;
import com.example.HR.Connect.DAO.EmployeeDAO;
import com.example.HR.Connect.models.Employee;
import com.example.HR.Connect.models.EmployeeRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeDAO employeeDAO;
    private final DepartmentDAO departmentDAO;

    public EmployeeService(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO) {
        this.employeeDAO = employeeDAO;
        this.departmentDAO = departmentDAO;
    }

    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }

    public Employee getEmployeeById(int id) {
        return employeeDAO.findById(id);
    }

    public List<Employee> searchEmployeeByName(String name) {
        requireNotBlank(name, "Name");
        return employeeDAO.searchByName(name.trim());
    }

    public Employee createEmployee(EmployeeRequest req) {
        validate(req, null);
        int newId = employeeDAO.insert(toEmployee(req));
        return employeeDAO.findById(newId);      // نرجعه مع اسم القسم والمدير
    }

    // يرجع null إذا لم يوجد الموظف
    public Employee updateEmployee(int id, EmployeeRequest req) {
        validate(req, id);
        boolean ok = employeeDAO.update(id, toEmployee(req));
        return ok ? employeeDAO.findById(id) : null;
    }

    public boolean deleteEmployee(int id) {
        return employeeDAO.deleteById(id);
    }

    private Employee toEmployee(EmployeeRequest r) {
        return new Employee(
                0,
                r.getName().trim(),
                r.getAddress().trim(),
                r.getPhoneNumber().trim(),
                r.getMatricule().trim(),
                r.getHireDate(),
                r.getJobTitle().trim(),
                r.getEmploymentType(),
                r.getSalaryStatus(),
                r.getTerminationDate(),
                r.getDepartmentId(),
                r.getManagerId()
        );
    }

    // currentId = رقم الموظف عند التعديل (null عند الإضافة)
    private void validate(EmployeeRequest r, Integer currentId) {
        if (r == null) throw new IllegalArgumentException("Employee data is required");

        requireNotBlank(r.getName(), "Name");
        requireNotBlank(r.getAddress(), "Address");
        requireNotBlank(r.getMatricule(), "Matricule");
        requireNotBlank(r.getJobTitle(), "Job title");

        if (r.getPhoneNumber() == null || !r.getPhoneNumber().trim().matches("[+0-9 ]{6,20}")) {
            throw new IllegalArgumentException("Phone must be 6-20 characters: digits, spaces or +");
        }
        if (r.getHireDate() == null) {
            throw new IllegalArgumentException("Hire date is required");
        }
        if (r.getEmploymentType() == null) {
            throw new IllegalArgumentException("Employment type is required");
        }
        if (r.getSalaryStatus() == null) {
            throw new IllegalArgumentException("Salary status is required");
        }
        if (r.getTerminationDate() != null && r.getTerminationDate().isBefore(r.getHireDate())) {
            throw new IllegalArgumentException("Termination date cannot be before hire date");
        }
        if (r.getDepartmentId() != null && departmentDAO.findById(r.getDepartmentId()) == null) {
            throw new IllegalArgumentException("No department with id " + r.getDepartmentId());
        }
        if (r.getManagerId() != null) {
            if (currentId != null && r.getManagerId().equals(currentId)) {
                throw new IllegalArgumentException("An employee cannot be his own manager");
            }
            if (employeeDAO.findById(r.getManagerId()) == null) {
                throw new IllegalArgumentException("No manager with id " + r.getManagerId());
            }
        }
    }

    private void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }
}