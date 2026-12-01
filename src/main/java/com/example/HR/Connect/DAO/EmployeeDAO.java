package com.example.HR.Connect.DAO;

import com.example.HR.Connect.models.Employee;

import java.util.List;

public interface EmployeeDAO {

    int insert(Employee employee);          // يرجع الرقم الجديد

    List<Employee> findAll();

    Employee findById(int id);

    List<Employee> searchByName(String name);

    boolean update(int id, Employee employee);

    boolean deleteById(int id);
}