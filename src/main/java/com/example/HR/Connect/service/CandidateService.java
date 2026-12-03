package com.example.HR.Connect.service;

import com.example.HR.Connect.DAO.CandidateDAO;
import com.example.HR.Connect.models.Candidate;
import com.example.HR.Connect.models.CandidateRequest;
import com.example.HR.Connect.models.CandidateSource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateService {

    private final CandidateDAO candidateDAO;

    public CandidateService(CandidateDAO candidateDAO) {
        this.candidateDAO = candidateDAO;
    }

    public List<Candidate> getAll() {
        return candidateDAO.findAll();
    }

    public Candidate getById(Long id) {
        return candidateDAO.findById(id);
    }

    public Candidate create(CandidateRequest req) {
        validate(req);
        Long newId = candidateDAO.insert(toCandidate(req));
        return candidateDAO.findById(newId);
    }

    // يرجع null إذا لم يوجد المرشح
    public Candidate update(Long id, CandidateRequest req) {
        validate(req);
        boolean ok = candidateDAO.update(id, toCandidate(req));
        return ok ? candidateDAO.findById(id) : null;
    }

    public boolean delete(Long id) {
        return candidateDAO.deleteById(id);
    }

    private Candidate toCandidate(CandidateRequest r) {
        return new Candidate(
                null,
                r.getFullName().trim(),
                r.getEmail().trim().toLowerCase(),   // حتى لا يتكرر نفس الإيميل بحروف مختلفة
                blankToNull(r.getPhone()),
                blankToNull(r.getCity()),
                blankToNull(r.getCurrentJobTitle()),
                r.getYearsExperience(),
                r.getSource() == null ? CandidateSource.OTHER : r.getSource(),
                blankToNull(r.getResumeUrl()),
                blankToNull(r.getLinkedinUrl()),
                blankToNull(r.getNotes())
        );
    }

    private void validate(CandidateRequest r) {
        if (r == null) throw new IllegalArgumentException("Candidate data is required");

        requireNotBlank(r.getFullName(), "Full name");
        requireNotBlank(r.getEmail(), "Email");

        if (!r.getEmail().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Email is not valid");
        }
        if (!isBlank(r.getPhone()) && !r.getPhone().trim().matches("[+0-9 ]{6,20}")) {
            throw new IllegalArgumentException("Phone must be 6-20 characters: digits, spaces or +");
        }
        if (r.getYearsExperience() != null && (r.getYearsExperience() < 0 || r.getYearsExperience() > 60)) {
            throw new IllegalArgumentException("Years of experience must be between 0 and 60");
        }
        // الروابط يجب أن تكون http/https فقط (حماية من javascript: وغيره)
        checkUrl(r.getResumeUrl(), "Resume link");
        checkUrl(r.getLinkedinUrl(), "LinkedIn link");

        if (!isBlank(r.getNotes()) && r.getNotes().length() > 1000) {
            throw new IllegalArgumentException("Notes must be at most 1000 characters");
        }
    }

    private void checkUrl(String url, String field) {
        if (!isBlank(url) && !url.trim().matches("(?i)^https?://\\S+$")) {
            throw new IllegalArgumentException(field + " must start with http:// or https://");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private String blankToNull(String s) {
        return isBlank(s) ? null : s.trim();
    }

    private void requireNotBlank(String value, String field) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
    }
}