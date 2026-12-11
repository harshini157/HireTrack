
package com.hiretrack.repository;

import com.hiretrack.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository
        extends JpaRepository<Feedback, Long> {

    List<Feedback> findByInterviewerId(Long interviewerId);

    Optional<Feedback> findByInterviewId(Long interviewId);

    boolean existsByInterviewId(Long interviewId);
}
