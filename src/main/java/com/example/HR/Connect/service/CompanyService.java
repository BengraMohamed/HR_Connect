package com.example.HR.Connect.service;

import com.example.HR.Connect.DAO.CompanyDAO;
import com.example.HR.Connect.models.Company;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyService {

    private final CompanyDAO companyDAO;

    public CompanyService(CompanyDAO companyDAO) {
        this.companyDAO = companyDAO;
    }

    public List<Company> getAll() {
        return companyDAO.findAll();
    }

    public Company getById(Long id) {
        return companyDAO.findById(id);
    }

    public List<Company> searchByName(String name) {
        requireNotBlank(name, "Name");
        return companyDAO.searchByName(name.trim());
    }

    public Company create(Company c) {
        validate(c);
        Long newId = companyDAO.insert(c);
        c.setId(newId);
        return c;
    }

    public boolean update(Long id, Company c) {
        validate(c);
        return companyDAO.update(id, c);
    }

    public boolean delete(Long id) {
        return companyDAO.deleteById(id);
    }

    private void validate(Company c) {
        if (c == null) throw new IllegalArgumentException("Company data is required");
        requireNotBlank(c.getName(), "Name");
        requireNotBlank(c.getCode(), "Code");
        if (c.getEmail() != null && !c.getEmail().isBlank() && !c.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email is not valid");
        }
        if (c.getActive() == null) c.setActive(true);
    }

    private void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }
}