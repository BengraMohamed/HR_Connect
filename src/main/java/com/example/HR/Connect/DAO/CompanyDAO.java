package com.example.HR.Connect.DAO;

import com.example.HR.Connect.models.Company;
import java.util.List;

public interface CompanyDAO {
    Long insert(Company company);          // يرجع الرقم الجديد
    List<Company> findAll();
    Company findById(Long id);
    List<Company> searchByName(String name);
    boolean update(Long id, Company company);
    boolean deleteById(Long id);
}