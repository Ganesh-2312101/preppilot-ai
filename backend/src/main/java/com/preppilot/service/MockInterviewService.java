package com.preppilot.service;

import com.preppilot.entity.MockInterview;
import com.preppilot.entity.User;
import com.preppilot.exception.ResourceNotFoundException;
import com.preppilot.repository.MockInterviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MockInterviewService {

    private final MockInterviewRepository interviewRepository;
    private final GeminiService geminiService;
    private final AgentActivityService activityService;

    public MockInterviewService(MockInterviewRepository interviewRepository,
                                GeminiService geminiService,
                                AgentActivityService activityService) {
        this.interviewRepository = interviewRepository;
        this.geminiService = geminiService;
        this.activityService = activityService;
    }

    public List<MockInterview> getUserInterviews(Long userId) {
        return interviewRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public MockInterview startInterview(User user, String interviewType) {
        String type = interviewType != null ? interviewType.toUpperCase() : "TECHNICAL";
        String question = switch (type) {
            case "BEHAVIORAL" -> "Tell me about a time you faced a tight deadline or technical disagreement. How did you resolve it and what was the measurable outcome?";
            case "SYSTEM_DESIGN" -> "Design a scalable URL shortener like bit.ly for 100M daily active users. Discuss API design, database schema, caching, and collision handling.";
            default -> "Given an array of integers and a target sum, how would you find two numbers that add up to the target in O(n) time? How would you handle duplicates and edge cases?";
        };

        MockInterview interview = new MockInterview();
        interview.setUserId(user.getId());
        interview.setRoleFocus(user.getTargetRole());
        interview.setInterviewType(type);
        interview.setQuestion(question);
        MockInterview saved = interviewRepository.save(interview);

        activityService.log(user, "MOCK_INTERVIEWER",
                "Started " + type + " mock interview",
                "Generated question for role: " + user.getTargetRole(), "SUCCESS");
        return saved;
    }

    @Transactional
    public MockInterview submitAnswer(User user, Long interviewId, String userAnswer) {
        MockInterview interview = interviewRepository.findById(interviewId)
                .filter(i -> i.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Mock interview not found"));

        interview.setUserAnswer(userAnswer);

        int wordCount = userAnswer != null ? userAnswer.trim().split("\\s+").length : 0;
        int commScore = Math.min(95, Math.max(55, 50 + wordCount));
        int techScore = Math.min(96, Math.max(58, 52 + (wordCount > 25 ? 30 : wordCount)));
        int overall = (commScore + techScore) / 2;

        String aiFeedback = geminiService.generateContent(
                "You are a senior technical interviewer. Give concise, constructive feedback (3 sentences max) on this candidate answer.",
                "Question: " + interview.getQuestion() + "\nAnswer: " + userAnswer
        );
        if (aiFeedback == null || aiFeedback.isBlank()) {
            aiFeedback = "Good structure and clarity. To reach a 90+ score, explicitly state time/space complexity, edge cases, and concrete metrics.";
        }

        interview.setCommunicationScore(commScore);
        interview.setTechnicalScore(techScore);
        interview.setOverallScore(overall);
        interview.setAiFeedback(aiFeedback);

        MockInterview saved = interviewRepository.save(interview);
        activityService.log(user, "INTERVIEW_EVALUATOR",
                "Scored " + interview.getInterviewType() + " interview: " + overall + "/100",
                aiFeedback, "SUCCESS");
        return saved;
    }
}
