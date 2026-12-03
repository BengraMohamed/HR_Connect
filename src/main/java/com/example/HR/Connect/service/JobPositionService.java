package com.example.HR.Connect.service;

import com.example.HR.Connect.DAO.DepartmentDAO;
import com.example.HR.Connect.DAO.EmployeeDAO;
import com.example.HR.Connect.DAO.JobPositionDAO;
import com.example.HR.Connect.models.JobPosition;
import com.example.HR.Connect.models.JobPositionRequest;
import com.example.HR.Connect.models.JobStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class JobPositionService {

    private final JobPositionDAO jobPositionDAO;
    private final DepartmentDAO departmentDAO;
    private final EmployeeDAO employeeDAO;

    public JobPositionService(JobPositionDAO jobPositionDAO,
                              DepartmentDAO departmentDAO,
                              EmployeeDAO employeeDAO) {
        this.jobPositionDAO = jobPositionDAO;
        this.departmentDAO = departmentDAO;
        this.employeeDAO = employeeDAO;
    }

    public List<JobPosition> getAll() {
        return jobPositionDAO.findAll();
    }

    public JobPosition getById(Long id) {
        return jobPositionDAO.findById(id);
    }

    public JobPosition create(JobPositionRequest req) {
        validate(req);
        Long newId = jobPositionDAO.insert(toJobPosition(req));
        return jobPositionDAO.findById(newId);   // نرجعه مع أسماء القسم والشركة والمدير
    }

    // يرجع null إذا لم يوجد المنصب
    public JobPosition update(Long id, JobPositionRequest req) {
        validate(req);
        boolean ok = jobPositionDAO.update(id, toJobPosition(req));
        return ok ? jobPositionDAO.findById(id) : null;
    }

    // زر Close / Reopen
    public JobPosition changeStatus(Long id, JobStatus status) {
        if (status == null) throw new IllegalArgumentException("Status is required");
        boolean ok = jobPositionDAO.updateStatus(id, status);
        return ok ? jobPositionDAO.findById(id) : null;
    }

    public boolean delete(Long id) {
        return jobPositionDAO.deleteById(id);
    }

    private JobPosition toJobPosition(JobPositionRequest r) {
        JobStatus status = r.getStatus() == null ? JobStatus.OPEN : r.getStatus();

        // إذا أُغلق المنصب بدون تاريخ إغلاق، نضع تاريخ اليوم (أو تاريخ الفتح إن كان في المستقبل)
        LocalDate closeDate = r.getCloseDate();
        if (status == JobStatus.CLOSED && closeDate == null) {
            LocalDate today = LocalDate.now();
            closeDate = today.isBefore(r.getOpenDate()) ? r.getOpenDate() : today;
        }

        return new JobPosition(
                null,
                r.getTitle().trim(),
                r.getDepartmentId(),
                r.getLocation().trim(),
                r.getEmploymentType(),
                r.getHeadcount(),
                status,
                r.getHiringManagerId(),
                r.getSalaryMin(),
                r.getSalaryMax(),
                r.getOpenDate(),
                closeDate
        );
    }

    private void validate(JobPositionRequest r) {
        if (r == null) throw new IllegalArgumentException("Job position data is required");

        requireNotBlank(r.getTitle(), "Title");
        requireNotBlank(r.getLocation(), "Location");

        if (r.getDepartmentId() == null) {
            throw new IllegalArgumentException("Department is required");
        }
        if (departmentDAO.findById(r.getDepartmentId()) == null) {
            throw new IllegalArgumentException("No department with id " + r.getDepartmentId());
        }
        if (r.getEmploymentType() == null) {
            throw new IllegalArgumentException("Employment type is required");
        }
        if (r.getHeadcount() == null || r.getHeadcount() < 1) {
            throw new IllegalArgumentException("Headcount must be at least 1");
        }
        if (r.getOpenDate() == null) {
            throw new IllegalArgumentException("Open date is required");
        }
        if (r.getCloseDate() != null && r.getCloseDate().isBefore(r.getOpenDate())) {
            throw new IllegalArgumentException("Close date cannot be before open date");
        }

        // الراتب
        if (r.getSalaryMin() != null && r.getSalaryMin().signum() < 0) {
            throw new IllegalArgumentException("Minimum salary cannot be negative");
        }
        if (r.getSalaryMax() != null && r.getSalaryMax().signum() < 0) {
            throw new IllegalArgumentException("Maximum salary cannot be negative");
        }
        if (r.getSalaryMin() != null && r.getSalaryMax() != null
                && r.getSalaryMin().compareTo(r.getSalaryMax()) > 0) {
            throw new IllegalArgumentException("Minimum salary cannot be greater than maximum salary");
        }

        // المدير (اختياري)
        if (r.getHiringManagerId() != null && employeeDAO.findById(r.getHiringManagerId()) == null) {
            throw new IllegalArgumentException("No employee with id " + r.getHiringManagerId());
        }
    }

    private void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }
}