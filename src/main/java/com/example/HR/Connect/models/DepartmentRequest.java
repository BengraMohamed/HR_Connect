package com.example.HR.Connect.models;

public class DepartmentRequest {
    private String name;
    private String code;
    private String description;
    private Long companyId;
    private Boolean active;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}