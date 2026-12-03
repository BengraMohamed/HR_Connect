package com.example.HR.Connect.DAO;

import com.example.HR.Connect.models.Candidate;

import java.util.List;

public interface CandidateDAO {
    Long insert(Candidate candidate);
    List<Candidate> findAll();
    Candidate findById(Long id);
    boolean update(Long id, Candidate candidate);
    boolean deleteById(Long id);
}