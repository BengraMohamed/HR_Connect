package com.example.HR.Connect.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class JobPositionRequest {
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

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public EmploymentType getEmploymentType() { return employmentType; }
    public void setEmploymentType(EmploymentType employmentType) { this.employmentType = employmentType; }
    public Integer getHeadcount() { return headcount; }
    public void setHeadcount(Integer headcount) { this.headcount = headcount; }
    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
    public Integer getHiringManagerId() { return hiringManagerId; }
    public void setHiringManagerId(Integer hiringManagerId) { this.hiringManagerId = hiringManagerId; }
    public BigDecimal getSalaryMin() { return salaryMin; }
    public void setSalaryMin(BigDecimal salaryMin) { this.salaryMin = salaryMin; }
    public BigDecimal getSalaryMax() { return salaryMax; }
    public void setSalaryMax(BigDecimal salaryMax) { this.salaryMax = salaryMax; }
    public LocalDate getOpenDate() { return openDate; }
    public void setOpenDate(LocalDate openDate) { this.openDate = openDate; }
    public LocalDate getCloseDate() { return closeDate; }
    public void setCloseDate(LocalDate closeDate) { this.closeDate = closeDate; }
}