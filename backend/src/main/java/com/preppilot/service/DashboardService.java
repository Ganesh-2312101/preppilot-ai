package com.preppilot.service;

import com.preppilot.entity.*;
import com.preppilot.repository.*;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final RoadmapItemRepository roadmapRepository;
    private final AssessmentRepository assessmentRepository;
    private final MockInterviewRepository interviewRepository;
    private final UserMemoryRepository memoryRepository;
    private final UserFeedbackRepository feedbackRepository;
    private final ChatSessionRepository sessionRepository;

    public DashboardService(RoadmapItemRepository roadmapRepository,
                            AssessmentRepository assessmentRepository,
                            MockInterviewRepository interviewRepository,
                            UserMemoryRepository memoryRepository,
                            UserFeedbackRepository feedbackRepository,
                            ChatSessionRepository sessionRepository) {
        this.roadmapRepository = roadmapRepository;
        this.assessmentRepository = assessmentRepository;
        this.interviewRepository = interviewRepository;
        this.memoryRepository = memoryRepository;
        this.feedbackRepository = feedbackRepository;
        this.sessionRepository = sessionRepository;
    }

    public Map<String, Object> getOverview(User user) {
        List<RoadmapItem> roadmap = roadmapRepository.findByUserIdOrderByWeekNumberAscDayNumberAsc(user.getId());
        long completedRoadmap = roadmap.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count();
        double roadmapPct = roadmap.isEmpty() ? 0 : Math.round((completedRoadmap * 1000.0) / roadmap.size()) / 10.0;

        List<Assessment> assessments = assessmentRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        double avgAssessment = assessments.stream()
                .filter(a -> a.getAccuracyPercent() != null)
                .mapToDouble(Assessment::getAccuracyPercent)
                .average()
                .orElse(0.0);

        List<MockInterview> interviews = interviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        double avgInterview = interviews.stream()
                .filter(i -> i.getOverallScore() != null)
                .mapToInt(MockInterview::getOverallScore)
                .average()
                .orElse(0.0);

        List<UserMemory> activeMemories = memoryRepository.findByUserIdAndIsActiveTrueOrderByConfidenceScoreDesc(user.getId());

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("roadmapTotal", roadmap.size());
        overview.put("roadmapCompleted", completedRoadmap);
        overview.put("roadmapCompletionPercent", roadmapPct);
        overview.put("assessmentsCount", assessments.size());
        overview.put("averageAssessmentScore", Math.round(avgAssessment * 10.0) / 10.0);
        overview.put("interviewsCount", interviews.size());
        overview.put("averageInterviewScore", Math.round(avgInterview * 10.0) / 10.0);
        overview.put("activeMemoriesCount", activeMemories.size());
        overview.put("preferredPace", user.getPreferredPace());
        String role = user.getTargetRole() != null ? user.getTargetRole() : "Software Engineer";
        List<Map<String, Object>> skills = switch (role) {
            case "Data Scientist / ML Engineer" -> List.of(
                    Map.of("skill", "Python & ML", "score", Math.min(95, Math.max(50, (int) avgAssessment + 8))),
                    Map.of("skill", "Statistics", "score", 80),
                    Map.of("skill", "Deep Learning", "score", Math.min(90, Math.max(45, (int) avgInterview))),
                    Map.of("skill", "SQL & Data", "score", 84),
                    Map.of("skill", "Communication", "score", Math.min(95, Math.max(55, (int) avgInterview + 4)))
            );
            case "Frontend Engineer" -> List.of(
                    Map.of("skill", "React & JS", "score", Math.min(95, Math.max(55, (int) avgAssessment + 10))),
                    Map.of("skill", "CSS & UI", "score", 86),
                    Map.of("skill", "Web Perf", "score", 76),
                    Map.of("skill", "DSA", "score", Math.min(90, Math.max(45, (int) avgAssessment))),
                    Map.of("skill", "Communication", "score", Math.min(95, Math.max(55, (int) avgInterview + 4)))
            );
            case "Product Manager" -> List.of(
                    Map.of("skill", "Product Sense", "score", 85),
                    Map.of("skill", "Analytics", "score", Math.min(92, Math.max(55, (int) avgAssessment + 6))),
                    Map.of("skill", "Execution", "score", 80),
                    Map.of("skill", "Tech Fluency", "score", 74),
                    Map.of("skill", "Leadership", "score", Math.min(95, Math.max(60, (int) avgInterview + 5)))
            );
            default -> List.of(
                    Map.of("skill", "DSA & Coding", "score", Math.min(95, Math.max(45, (int) avgAssessment + 5))),
                    Map.of("skill", "System Design", "score", Math.min(90, Math.max(40, (int) avgInterview))),
                    Map.of("skill", "Core CS", "score", 78),
                    Map.of("skill", "Aptitude", "score", 82),
                    Map.of("skill", "Communication", "score", Math.min(95, Math.max(55, (int) avgInterview + 4)))
            );
        };
        overview.put("skillBreakdown", skills);
        return overview;
    }

    public Map<String, Object> getSessionComparison(User user) {
        List<ChatSession> sessions = sessionRepository.findByUserIdOrderBySessionNumberDesc(user.getId());
        List<UserFeedback> feedbacks = feedbackRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        List<UserMemory> memories = memoryRepository.findByUserIdAndIsActiveTrueOrderByConfidenceScoreDesc(user.getId());

        Map<String, Object> session1 = new LinkedHashMap<>();
        session1.put("label", "Session 1 (Cold Start)");
        session1.put("personalizationScore", 32);
        session1.put("memoriesUsed", 0);
        session1.put("clarificationsAsked", 3);
        session1.put("roadmapRelevance", "Generic SWE template");
        session1.put("pace", "BALANCED (Default)");
        session1.put("samplePrompt", "I want to prepare for Software Engineer placements.");
        session1.put("sampleAdaptation", "Asked 3 discovery questions to identify timeline, weak topics, and preferred pace.");

        Map<String, Object> session5 = new LinkedHashMap<>();
        session5.put("label", "Session 5 (Memory-Adapted)");
        session5.put("personalizationScore", Math.min(98, 65 + memories.size() * 6));
        session5.put("memoriesUsed", memories.size());
        session5.put("clarificationsAsked", 0);
        session5.put("roadmapRelevance", "Targeted: " + user.getTargetCompanies() + " + Weak-Topic Drills");
        session5.put("pace", user.getPreferredPace() + " (Feedback-Tuned)");
        session5.put("samplePrompt", "What should I focus on today?");
        session5.put("sampleAdaptation", "Automatically recalled " + memories.size() + " persistent memories & " + feedbacks.size() + " feedback signals to prioritize weak areas.");

        return Map.of(
                "totalSessions", sessions.size(),
                "session1", session1,
                "session5", session5,
                "progression", List.of(
                        Map.of("session", "Session 1", "personalization", 32, "accuracy", 58),
                        Map.of("session", "Session 2", "personalization", 54, "accuracy", 65),
                        Map.of("session", "Session 3", "personalization", 71, "accuracy", 73),
                        Map.of("session", "Session 4", "personalization", 84, "accuracy", 81),
                        Map.of("session", "Session 5", "personalization", Math.min(98, 65 + memories.size() * 6), "accuracy", 88)
                )
        );
    }
}
