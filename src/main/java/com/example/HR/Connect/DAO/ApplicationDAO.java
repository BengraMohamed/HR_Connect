package com.example.HR.Connect.DAO;

import com.example.HR.Connect.models.Application;
import com.example.HR.Connect.models.ApplicationStatus;

import java.util.List;

public interface ApplicationDAO {
    Long insert(Application application);
    List<Application> findAll();
    Application findById(Long id);
    boolean update(Long id, Application application);       // لا يغيّر المرشح ولا المنصب
    boolean updateStatus(Long id, ApplicationStatus status);
    boolean deleteById(Long id);
    int countHired(Long jobPositionId);                     // كم شخصًا وُظّف في هذا المنصب
}