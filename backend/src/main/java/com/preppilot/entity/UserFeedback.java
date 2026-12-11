package com.preppilot.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_feedback")
public class UserFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private Long sessionId;

    @Column(nullable = false, length = 50)
    private String feedbackType; // TOO_HARD, TOO_EASY, MORE_PRACTICE, PACE_ADJUST, HELPFUL

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(columnDefinition = "TEXT")
    private String adaptationApplied;

    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public String getFeedbackType() { return feedbackType; }
    public void setFeedbackType(String feedbackType) { this.feedbackType = feedbackType; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getAdaptationApplied() { return adaptationApplied; }
    public void setAdaptationApplied(String adaptationApplied) { this.adaptationApplied = adaptationApplied; }
    public Instant getCreatedAt() { return createdAt; }
}
