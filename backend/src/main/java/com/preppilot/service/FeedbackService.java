package com.preppilot.service;

import com.preppilot.entity.User;
import com.preppilot.entity.UserFeedback;
import com.preppilot.repository.UserFeedbackRepository;
import com.preppilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final UserFeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final MemoryService memoryService;
    private final RoadmapService roadmapService;
    private final AgentActivityService activityService;

    public FeedbackService(UserFeedbackRepository feedbackRepository,
                           UserRepository userRepository,
                           MemoryService memoryService,
                           RoadmapService roadmapService,
                           AgentActivityService activityService) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
        this.memoryService = memoryService;
        this.roadmapService = roadmapService;
        this.activityService = activityService;
    }

    public List<UserFeedback> getUserFeedback(Long userId) {
        return feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public UserFeedback submitFeedback(User user, Long sessionId, String feedbackType, String comment) {
        String type = feedbackType != null ? feedbackType.toUpperCase() : "HELPFUL";
        String adaptation = switch (type) {
            case "TOO_HARD" -> {
                user.setPreferredPace("LIGHT");
                userRepository.save(user);
                roadmapService.generatePersonalizedRoadmap(user, null);
                yield "Reduced daily task difficulty to EASY/LIGHT (45 min) and rebalanced roadmap.";
            }
            case "TOO_EASY" -> {
                user.setPreferredPace("INTENSIVE");
                userRepository.save(user);
                roadmapService.generatePersonalizedRoadmap(user, null);
                yield "Upgraded roadmap difficulty to HARD/INTENSIVE (90 min) with advanced patterns.";
            }
            case "MORE_PRACTICE" -> {
                roadmapService.generatePersonalizedRoadmap(user, "Hands-on Coding Drills");
                yield "Added extra hands-on coding & aptitude practice blocks to your weekly plan.";
            }
            default -> "Recorded positive feedback; maintaining current balanced trajectory.";
        };

        UserFeedback fb = new UserFeedback();
        fb.setUserId(user.getId());
        fb.setSessionId(sessionId);
        fb.setFeedbackType(type);
        fb.setComment(comment);
        fb.setAdaptationApplied(adaptation);
        UserFeedback saved = feedbackRepository.save(fb);

        memoryService.upsertMemory(user, "FEEDBACK", "latest_feedback_" + type.toLowerCase(),
                adaptation, 0.94, sessionId != null ? sessionId.intValue() : 1);

        activityService.log(user, "ADAPTIVE_LEARNER",
                "Applied feedback [" + type + "]",
                adaptation, "SUCCESS");
        return saved;
    }
}
