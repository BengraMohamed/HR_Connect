package com.example.HR.Connect.service;

import com.example.HR.Connect.DAO.ApplicationDAO;
import com.example.HR.Connect.DAO.JobPositionDAO;
import com.example.HR.Connect.models.Application;
import com.example.HR.Connect.models.ApplicationRequest;
import com.example.HR.Connect.models.ApplicationStatus;
import com.example.HR.Connect.models.JobPosition;
import com.example.HR.Connect.models.JobStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationDAO applicationDAO;
    private final JobPositionDAO jobPositionDAO;

    public ApplicationService(ApplicationDAO applicationDAO, JobPositionDAO jobPositionDAO) {
        this.applicationDAO = applicationDAO;
        this.jobPositionDAO = jobPositionDAO;
    }

    public List<Application> getAll() {
        return applicationDAO.findAll();
    }

    public Application getById(Long id) {
        return applicationDAO.findById(id);
    }

    // ===== إنشاء طلب =====
    public Application create(ApplicationRequest req) {
        validateCommon(req);

        if (req.getCandidateId() == null) throw new IllegalArgumentException("Candidate is required");
        if (req.getJobPositionId() == null) throw new IllegalArgumentException("Job position is required");

        JobPosition job = jobPositionDAO.findById(req.getJobPositionId());
        if (job == null) {
            throw new IllegalArgumentException("No job position with id " + req.getJobPositionId());
        }
        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException("This position is not open for applications");
        }

        ApplicationStatus status = req.getStatus() == null ? ApplicationStatus.APPLIED : req.getStatus();
        checkSeats(job, status, null);

        // إذا كان المرشح غير موجود ترفضه القاعدة برسالة واضحة (من ApplicationDAOImpl)
        Long newId = applicationDAO.insert(toApplication(req, status));
        autoClosePosition(job.getId());
        return applicationDAO.findById(newId);
    }

    // ===== تعديل طلب (يرجع null إذا لم يوجد) =====
    public Application update(Long id, ApplicationRequest req) {
        Application existing = applicationDAO.findById(id);
        if (existing == null) return null;

        validateCommon(req);
        if (req.getStatus() == null) throw new IllegalArgumentException("Status is required");

        JobPosition job = jobPositionDAO.findById(existing.getJobPositionId());
        checkSeats(job, req.getStatus(), existing);

        // المرشح والمنصب يبقيان كما هما، نأخذهما من الطلب الموجود
        req.setCandidateId(existing.getCandidateId());
        req.setJobPositionId(existing.getJobPositionId());

        applicationDAO.update(id, toApplication(req, req.getStatus()));
        autoClosePosition(existing.getJobPositionId());
        return applicationDAO.findById(id);
    }

    // ===== نقل الطلب لمرحلة أخرى =====
    public Application changeStatus(Long id, ApplicationStatus status) {
        if (status == null) throw new IllegalArgumentException("Status is required");

        Application existing = applicationDAO.findById(id);
        if (existing == null) return null;

        JobPosition job = jobPositionDAO.findById(existing.getJobPositionId());
        checkSeats(job, status, existing);

        applicationDAO.updateStatus(id, status);
        autoClosePosition(existing.getJobPositionId());
        return applicationDAO.findById(id);
    }

    public boolean delete(Long id) {
        return applicationDAO.deleteById(id);
    }

    // ===== قاعدة: لا يمكن توظيف أكثر من عدد المقاعد =====
    private void checkSeats(JobPosition job, ApplicationStatus newStatus, Application existing) {
        if (newStatus != ApplicationStatus.HIRED) return;
        // إذا كان موظَّفًا أصلًا فلا نحسبه مرتين
        if (existing != null && existing.getStatus() == ApplicationStatus.HIRED) return;

        if (applicationDAO.countHired(job.getId()) >= job.getHeadcount()) {
            throw new IllegalArgumentException("All seats of this position are already filled");
        }
    }

    // ===== إغلاق المنصب تلقائيًا عند اكتمال العدد =====
    private void autoClosePosition(Long jobId) {
        JobPosition job = jobPositionDAO.findById(jobId);
        if (job == null || job.getStatus() == JobStatus.CLOSED) return;

        if (applicationDAO.countHired(jobId) >= job.getHeadcount()) {
            jobPositionDAO.updateStatus(jobId, JobStatus.CLOSED);
        }
    }

    private Application toApplication(ApplicationRequest r, ApplicationStatus status) {
        String notes = (r.getNotes() == null || r.getNotes().isBlank()) ? null : r.getNotes().trim();
        return new Application(
                null,
                r.getCandidateId(),
                r.getJobPositionId(),
                status,
                r.getAppliedDate() == null ? LocalDate.now() : r.getAppliedDate(),
                r.getExpectedSalary(),
                r.getInterviewDate(),
                r.getRating(),
                notes
        );
    }

    private void validateCommon(ApplicationRequest r) {
        if (r == null) throw new IllegalArgumentException("Application data is required");

        if (r.getRating() != null && (r.getRating() < 1 || r.getRating() > 5)) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        if (r.getExpectedSalary() != null && r.getExpectedSalary().signum() < 0) {
            throw new IllegalArgumentException("Expected salary cannot be negative");
        }
        if (r.getNotes() != null && r.getNotes().length() > 1000) {
            throw new IllegalArgumentException("Notes must be at most 1000 characters");
        }
    }
}