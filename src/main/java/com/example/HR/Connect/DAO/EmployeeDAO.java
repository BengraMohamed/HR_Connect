//EmployeeDAO (الواجهة / Interface): قائمة بما يجب فعله، دون كيفية فعله.

//DAO اختصار Data Access Object، أي «كائن الوصول إلى البيانات».
package com.example.HR.Connect.DAO;

import com.example.HR.Connect.models.Employee;

import java.util.List;

public interface EmployeeDAO {

    void insertRow(String name, String address, String phoneNumber);

    List<Employee> readData();

    Employee searchById(int id);

    List<Employee> searchByName(String name);

    boolean updateNameById(int id, String newName);

    boolean deleteRowById(int id);
}


