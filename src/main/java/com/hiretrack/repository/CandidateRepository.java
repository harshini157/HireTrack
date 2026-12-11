package com.hiretrack.repository;
import com.hiretrack.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CandidateRepository extends JpaRepository<Candidate,Long>{}