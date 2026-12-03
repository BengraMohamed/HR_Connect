package com.example.HR.Connect.models;

// جسم طلب تغيير المرحلة فقط: {"status": "INTERVIEW"}
public class ApplicationStatusRequest {
    private ApplicationStatus status;

    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
}