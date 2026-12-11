package com.hiretrack.repository;

import com.hiretrack.model.Interviewer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewerRepository extends JpaRepository<Interviewer, Long> {

    boolean existsByEmail(String email);

}