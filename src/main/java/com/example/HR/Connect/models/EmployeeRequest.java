package com.example.HR.Connect.models;

import java.time.LocalDate;

public class EmployeeRequest {
    private String name;
    private String address;
    private String phoneNumber;
    private String matricule;
    private LocalDate hireDate;
    private String jobTitle;
    private EmploymentType employmentType;
    private SalaryStatus salaryStatus;
    private LocalDate terminationDate;
    private Long departmentId;
    private Integer managerId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public EmploymentType getEmploymentType() { return employmentType; }
    public void setEmploymentType(EmploymentType employmentType) { this.employmentType = employmentType; }
    public SalaryStatus getSalaryStatus() { return salaryStatus; }
    public void setSalaryStatus(SalaryStatus salaryStatus) { this.salaryStatus = salaryStatus; }
    public LocalDate getTerminationDate() { return terminationDate; }
    public void setTerminationDate(LocalDate terminationDate) { this.terminationDate = terminationDate; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public Integer getManagerId() { return managerId; }
    public void setManagerId(Integer managerId) { this.managerId = managerId; }
}