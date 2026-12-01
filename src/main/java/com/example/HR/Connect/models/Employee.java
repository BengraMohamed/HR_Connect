package com.example.HR.Connect.models;

import java.time.LocalDate;

public class Employee extends Person {

    private int id;
    private String matricule;
    private LocalDate hireDate;
    private String jobTitle;
    private EmploymentType employmentType;
    private SalaryStatus salaryStatus;
    private LocalDate terminationDate;
    private Long departmentId;
    private Integer managerId;

    // للقراءة فقط (تأتي من JOIN)
    private String departmentName;
    private String managerName;

    public Employee(int id, String name, String address, String phoneNumber,
                    String matricule, LocalDate hireDate, String jobTitle,
                    EmploymentType employmentType, SalaryStatus salaryStatus,
                    LocalDate terminationDate, Long departmentId, Integer managerId) {
        super(name, address, phoneNumber);
        this.id = id;
        this.matricule = matricule;
        this.hireDate = hireDate;
        this.jobTitle = jobTitle;
        this.employmentType = employmentType;
        this.salaryStatus = salaryStatus;
        this.terminationDate = terminationDate;
        this.departmentId = departmentId;
        this.managerId = managerId;
    }

    public int getId() { return id; }
    public String getMatricule() { return matricule; }
    public LocalDate getHireDate() { return hireDate; }
    public String getJobTitle() { return jobTitle; }
    public EmploymentType getEmploymentType() { return employmentType; }
    public SalaryStatus getSalaryStatus() { return salaryStatus; }
    public LocalDate getTerminationDate() { return terminationDate; }
    public Long getDepartmentId() { return departmentId; }
    public Integer getManagerId() { return managerId; }
    public String getDepartmentName() { return departmentName; }
    public String getManagerName() { return managerName; }

    // الموظف نشط إذا لم يكن له تاريخ إنهاء
    public boolean isActive() { return terminationDate == null; }

    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    @Override
    public String toString() {
        return id + " " + matricule + " " + super.toString();
    }
}