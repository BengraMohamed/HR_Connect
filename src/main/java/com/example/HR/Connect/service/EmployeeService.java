
//Notes :
//after the you made a command the service checks if everything well then it accept it
//وإذا كان كل شيء سليماً، يحوّل طلبك إلى الخزنة.
//لو لم يوجد Service، لوصلت بيانات فارغة أو أرقام هواتف خاطئة إلى القاعدة.
//
package com.example.HR.Connect.service;

import com.example.HR.Connect.DAO.EmployeeDAO;
import com.example.HR.Connect.models.Employee;

import java.util.List;
import org.springframework.stereotype.Service;
@Service

public class EmployeeService {

    private final EmployeeDAO employeeDAO;

    public EmployeeService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public List<Employee> getAllEmployees() {
        return employeeDAO.readData();
    }

    public Employee getEmployeeById(int id) {
        return employeeDAO.searchById(id);
    }

    public List<Employee> searchEmployeeByName(String name) {
        requireNotBlank(name, "Name");
        return employeeDAO.searchByName(name.trim());
    }

    public void addEmployee(String name, String address, String phoneNumber) {
        requireNotBlank(name, "Name");
        requireNotBlank(address, "Address");
        if (phoneNumber == null || !phoneNumber.trim().matches("[+0-9 ]{6,20}")) {
            throw new IllegalArgumentException("Phone must be 6-20 characters: digits, spaces or +");
        }
        employeeDAO.insertRow(name.trim(), address.trim(), phoneNumber.trim());
    }

    public boolean updateEmployeeName(int id, String newName) {
        requireNotBlank(newName, "New name");
        return employeeDAO.updateNameById(id, newName.trim());
    }

    public boolean deleteEmployee(int id) {
        return employeeDAO.deleteRowById(id);
    }

    private void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }
}