package com.example.HR.Connect.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Application {

    private Long id;
    private Long candidateId;
    private Long jobPositionId;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private BigDecimal expectedSalary;
    private LocalDate interviewDate;
    private Integer rating;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // للقراءة فقط (تأتي من JOIN)
    private String candidateName;
    private String candidateEmail;
    private String jobTitle;
    private String departmentName;
    private String companyName;

    public Application(Long id, Long candidateId, Long jobPositionId, ApplicationStatus status,
                       LocalDate appliedDate, BigDecimal expectedSalary, LocalDate interviewDate,
                       Integer rating, String notes) {
        this.id = id;
        this.candidateId = candidateId;
        this.jobPositionId = jobPositionId;
        this.status = status;
        this.appliedDate = appliedDate;
        this.expectedSalary = expectedSalary;
        this.interviewDate = interviewDate;
        this.rating = rating;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public Long getJobPositionId() { return jobPositionId; }
    public ApplicationStatus getStatus() { return status; }
    public LocalDate getAppliedDate() { return appliedDate; }
    public BigDecimal getExpectedSalary() { return expectedSalary; }
    public LocalDate getInterviewDate() { return interviewDate; }
    public Integer getRating() { return rating; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getCandidateName() { return candidateName; }
    public String getCandidateEmail() { return candidateEmail; }
    public String getJobTitle() { return jobTitle; }
    public String getDepartmentName() { return departmentName; }
    public String getCompanyName() { return companyName; }

    public void setId(Long id) { this.id = id; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }
    public void setCandidateEmail(String candidateEmail) { this.candidateEmail = candidateEmail; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    @Override
    public String toString() {
        return "Application{id=" + id + ", candidateId=" + candidateId +
                ", jobPositionId=" + jobPositionId + ", status=" + status + "}";
    }
}