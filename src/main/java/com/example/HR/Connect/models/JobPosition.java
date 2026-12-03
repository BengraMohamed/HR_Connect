package com.example.HR.Connect.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class JobPosition {

    private Long id;
    private String title;
    private Long departmentId;
    private String location;
    private EmploymentType employmentType;
    private Integer headcount;
    private JobStatus status;
    private Integer hiringManagerId;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private LocalDate openDate;
    private LocalDate closeDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // للقراءة فقط (تأتي من JOIN)
    private String departmentName;
    private String companyName;
    private String hiringManagerName;


    // للقراءة فقط (تأتي من استعلام فرعي)
    private int hiredCount;
    private int applicationsCount;



    public JobPosition(Long id, String title, Long departmentId, String location,
                       EmploymentType employmentType, Integer headcount, JobStatus status,
                       Integer hiringManagerId, BigDecimal salaryMin, BigDecimal salaryMax,
                       LocalDate openDate, LocalDate closeDate) {
        this.id = id;
        this.title = title;
        this.departmentId = departmentId;
        this.location = location;
        this.employmentType = employmentType;
        this.headcount = headcount;
        this.status = status;
        this.hiringManagerId = hiringManagerId;
        this.salaryMin = salaryMin;
        this.salaryMax = salaryMax;
        this.openDate = openDate;
        this.closeDate = closeDate;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Long getDepartmentId() { return departmentId; }
    public String getLocation() { return location; }
    public EmploymentType getEmploymentType() { return employmentType; }
    public Integer getHeadcount() { return headcount; }
    public JobStatus getStatus() { return status; }
    public Integer getHiringManagerId() { return hiringManagerId; }
    public BigDecimal getSalaryMin() { return salaryMin; }
    public BigDecimal getSalaryMax() { return salaryMax; }
    public LocalDate getOpenDate() { return openDate; }
    public LocalDate getCloseDate() { return closeDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getDepartmentName() { return departmentName; }
    public String getCompanyName() { return companyName; }
    public String getHiringManagerName() { return hiringManagerName; }
    public int getHiredCount() { return hiredCount; }
    public int getApplicationsCount() { return applicationsCount; }

    public void setId(Long id) { this.id = id; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public void setHiringManagerName(String hiringManagerName) { this.hiringManagerName = hiringManagerName; }
    public void setHiredCount(int hiredCount) { this.hiredCount = hiredCount; }
    public void setApplicationsCount(int applicationsCount) { this.applicationsCount = applicationsCount; }
    @Override
    public String toString() {
        return "JobPosition{id=" + id + ", title='" + title + "', status=" + status +
                ", headcount=" + headcount + "}";
    }
}