package com.preppilot.service;

import com.preppilot.entity.Assessment;
import com.preppilot.entity.User;
import com.preppilot.repository.AssessmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final MemoryService memoryService;
    private final AgentActivityService activityService;

    public AssessmentService(AssessmentRepository assessmentRepository,
                             MemoryService memoryService,
                             AgentActivityService activityService) {
        this.assessmentRepository = assessmentRepository;
        this.memoryService = memoryService;
        this.activityService = activityService;
    }

    public List<Assessment> getUserAssessments(Long userId) {
        return assessmentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Assessment submitAssessment(User user, String title, String category, String difficulty,
                                       int score, int maxScore, int timeTakenMinutes, String weakTopics) {
        Assessment a = new Assessment();
        a.setUserId(user.getId());
        a.setTitle(title);
        a.setCategory(category);
        a.setDifficulty(difficulty != null ? difficulty : "MEDIUM");
        a.setScore(score);
        a.setMaxScore(maxScore > 0 ? maxScore : 100);
        double accuracy = (score * 100.0) / a.getMaxScore();
        a.setAccuracyPercent(Math.round(accuracy * 10.0) / 10.0);
        a.setTimeTakenMinutes(timeTakenMinutes);
        a.setWeakTopics(weakTopics);
        a.setStatus("COMPLETED");

        String feedback = accuracy >= 80
                ? "Strong performance! Ready to advance to harder " + category + " challenges."
                : "Needs targeted reinforcement in: " + (weakTopics != null && !weakTopics.isBlank() ? weakTopics : category) + ".";
        a.setFeedbackSummary(feedback);

        Assessment saved = assessmentRepository.save(a);

        if (accuracy < 75 && weakTopics != null && !weakTopics.isBlank()) {
            memoryService.upsertMemory(user, "WEAKNESS", "assessment_weakness_" + category.toLowerCase(),
                    weakTopics, 0.90, 1);
        }

        activityService.log(user, "ASSESSMENT_EVALUATOR",
                "Evaluated " + title + " (" + score + "/" + a.getMaxScore() + ")",
                feedback, "SUCCESS");
        return saved;
    }
}
