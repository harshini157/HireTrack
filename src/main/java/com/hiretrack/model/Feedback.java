
package com.hiretrack.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "feedback",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"interview_id"}
        )
    }
)
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "interview_id", nullable = false)
    private Interview interview;

    @ManyToOne(optional = false)
    @JoinColumn(name = "interviewer_id", nullable = false)
    private Interviewer interviewer;

    private int technicalRating;
    private int communicationRating;
    private int problemSolvingRating;

    @Column(length = 2000)
    private String comments;

    private String recommendation;

    private LocalDateTime submittedAt;

    public Feedback() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Interview getInterview() {
        return interview;
    }

    public void setInterview(Interview interview) {
        this.interview = interview;
    }

    public Interviewer getInterviewer() {
        return interviewer;
    }

    public void setInterviewer(Interviewer interviewer) {
        this.interviewer = interviewer;
    }

    public int getTechnicalRating() {
        return technicalRating;
    }

    public void setTechnicalRating(int rating) {
        this.technicalRating = rating;
    }

    public int getCommunicationRating() {
        return communicationRating;
    }

    public void setCommunicationRating(int rating) {
        this.communicationRating = rating;
    }

    public int getProblemSolvingRating() {
        return problemSolvingRating;
    }

    public void setProblemSolvingRating(int rating) {
        this.problemSolvingRating = rating;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}

