package com.example.HR.Connect.models;

import java.time.LocalDateTime;

public class Candidate {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String city;
    private String currentJobTitle;
    private Integer yearsExperience;
    private CandidateSource source;
    private String resumeUrl;
    private String linkedinUrl;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // للقراءة فقط (يأتي من استعلام فرعي)
    private int applicationsCount;

    public Candidate(Long id, String fullName, String email, String phone, String city,
                     String currentJobTitle, Integer yearsExperience, CandidateSource source,
                     String resumeUrl, String linkedinUrl, String notes) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.currentJobTitle = currentJobTitle;
        this.yearsExperience = yearsExperience;
        this.source = source;
        this.resumeUrl = resumeUrl;
        this.linkedinUrl = linkedinUrl;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
    public String getCurrentJobTitle() { return currentJobTitle; }
    public Integer getYearsExperience() { return yearsExperience; }
    public CandidateSource getSource() { return source; }
    public String getResumeUrl() { return resumeUrl; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public int getApplicationsCount() { return applicationsCount; }

    public void setId(Long id) { this.id = id; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setApplicationsCount(int applicationsCount) { this.applicationsCount = applicationsCount; }

    @Override
    public String toString() {
        return "Candidate{id=" + id + ", fullName='" + fullName + "', email='" + email + "'}";
    }
}