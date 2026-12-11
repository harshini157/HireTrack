
package com.hiretrack.repository;

import com.hiretrack.model.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    // Check interviewer schedule overlap
    List<Interview> findByInterviewerIdAndStatusNotAndStartTimeLessThanAndEndTimeGreaterThan(
            Long interviewerId,
            String status,
            LocalDateTime end,
            LocalDateTime start
    );

    // Check candidate schedule overlap
    List<Interview> findByCandidateIdAndStatusNotAndStartTimeLessThanAndEndTimeGreaterThan(
            Long candidateId,
            String status,
            LocalDateTime end,
            LocalDateTime start
    );

    // Count interviews by status
    long countByStatus(String status);

    // Get all interviews assigned to a particular interviewer
    List<Interview> findByInterviewerIdOrderByStartTimeAsc(Long interviewerId);
}
