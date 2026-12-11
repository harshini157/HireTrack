
package com.hiretrack.controller;

import com.hiretrack.model.Interview;
import com.hiretrack.repository.InterviewRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/interviewer")
public class InterviewerController {

    private final InterviewRepository interviews;

    public InterviewerController(InterviewRepository interviews) {
        this.interviews = interviews;
    }

    // View interviews assigned to the logged-in interviewer
    @PreAuthorize("hasRole('INTERVIEWER')")
    @GetMapping("/my-interviews")
    public List<Interview> myInterviews(HttpSession session) {

        Object interviewerId =
                session.getAttribute("interviewerId");

        if (interviewerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Interviewer account is not linked properly."
            );
        }

        return interviews.findByInterviewerIdOrderByStartTimeAsc(
                Long.valueOf(interviewerId.toString())
        );
    }
}
