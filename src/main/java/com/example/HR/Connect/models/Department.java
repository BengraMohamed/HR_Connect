package com.example.HR.Connect.models;

import java.time.LocalDateTime;

public class Department {

    private Long id;
    private String name;
    private String code;
    private String description;
    private Long companyId;
    private Boolean active;
    private LocalDateTime createdAt;   // جديد
    private LocalDateTime updatedAt;   // جديد

    public Department(Long id, String name, String code, String description,
                      Long companyId, Boolean active) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.companyId = companyId;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getDescription() { return description; }
    public Long getCompanyId() { return companyId; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCode(String code) { this.code = code; }
    public void setDescription(String description) { this.description = description; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public void setActive(Boolean active) { this.active = active; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", code='" + code + '\'' +
                ", description='" + description + '\'' +
                ", companyId=" + companyId +
                ", active=" + active +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}