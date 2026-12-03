package com.example.HR.Connect.models;

// جسم طلب تغيير الحالة فقط: {"status": "CLOSED"}
public class JobStatusRequest {
    private JobStatus status;

    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
}