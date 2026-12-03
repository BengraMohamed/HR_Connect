package com.example.HR.Connect.DAO;

import com.example.HR.Connect.models.JobPosition;
import com.example.HR.Connect.models.JobStatus;

import java.util.List;

public interface JobPositionDAO {
    Long insert(JobPosition position);       // يرجع الرقم الجديد
    List<JobPosition> findAll();
    JobPosition findById(Long id);
    boolean update(Long id, JobPosition position);
    boolean updateStatus(Long id, JobStatus status);
    boolean deleteById(Long id);
}