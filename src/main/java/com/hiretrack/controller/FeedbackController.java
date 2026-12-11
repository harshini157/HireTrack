
package com.hiretrack.controller;

import com.hiretrack.model.*;
import com.hiretrack.repository.*;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackRepository feedbacks;
    private final InterviewRepository interviews;
    private final InterviewerRepository interviewers;

    public FeedbackController(
            FeedbackRepository feedbacks,
            InterviewRepository interviews,
            InterviewerRepository interviewers) {

        this.feedbacks = feedbacks;
        this.interviews = interviews;
        this.interviewers = interviewers;
    }

    // HR can view all feedback
    @GetMapping
    public ResponseEntity<?> allFeedback(HttpSession session) {

        if (!"HR".equals(session.getAttribute("userRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "HR access required"));
        }

        return ResponseEntity.ok(feedbacks.findAll());
    }

    // Interviewer can view only their own feedback
    @GetMapping("/my")
    public ResponseEntity<?> myFeedback(HttpSession session) {

        if (!"INTERVIEWER".equals(
                session.getAttribute("userRole"))) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Interviewer access required"));
        }

        Long interviewerId =
                (Long) session.getAttribute("interviewerId");

        if (interviewerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Interviewer account is not linked"));
        }

        return ResponseEntity.ok(
                feedbacks.findByInterviewerId(interviewerId));
    }

    // Submit feedback for an assigned interview
    @PostMapping
    public ResponseEntity<?> submitFeedback(
            @RequestBody Map<String, Object> body,
            HttpSession session) {

        if (!"INTERVIEWER".equals(
                session.getAttribute("userRole"))) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Interviewer access required"));
        }

        Long interviewerId =
                (Long) session.getAttribute("interviewerId");

        if (interviewerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Interviewer account is not linked"));
        }

        try {
            Long interviewId =
                    Long.valueOf(body.get("interviewId").toString());

            int technical =
                    Integer.parseInt(body.get("technicalRating").toString());

            int communication =
                    Integer.parseInt(body.get("communicationRating").toString());

            int problemSolving =
                    Integer.parseInt(body.get("problemSolvingRating").toString());

            String comments =
                    String.valueOf(body.getOrDefault("comments", ""));

            String recommendation =
                    String.valueOf(body.get("recommendation"));

            if (technical < 1 || technical > 5 ||
                communication < 1 || communication > 5 ||
                problemSolving < 1 || problemSolving > 5) {

                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Ratings must be between 1 and 5"));
            }

            if (!List.of("Selected", "Rejected", "On Hold")
                    .contains(recommendation)) {

                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid recommendation"));
            }

            Interview interview = interviews.findById(interviewId)
                    .orElse(null);

            if (interview == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Interview not found"));
            }

            if (!interview.getInterviewer().getId()
                    .equals(interviewerId)) {

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "This interview is not assigned to you"));
            }

            if (!"Completed".equals(interview.getStatus())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Feedback can be submitted only after interview completion"));
            }

            if (feedbacks.existsByInterviewId(interviewId)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "Feedback already submitted"));
            }

            Interviewer interviewer =
                    interviewers.findById(interviewerId).orElseThrow();

            Feedback feedback = new Feedback();

            feedback.setInterview(interview);
            feedback.setInterviewer(interviewer);
            feedback.setTechnicalRating(technical);
            feedback.setCommunicationRating(communication);
            feedback.setProblemSolvingRating(problemSolving);
            feedback.setComments(comments);
            feedback.setRecommendation(recommendation);
            feedback.setSubmittedAt(LocalDateTime.now());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(feedbacks.save(feedback));

        } catch (Exception e) {
    e.printStackTrace();

    return ResponseEntity.badRequest().body(
        Map.of("message", e.getMessage() == null
            ? "Unknown error"
            : e.getMessage())
    );
}
    }
}

