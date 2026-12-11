package com.preppilot.controller;

import com.preppilot.entity.Assessment;
import com.preppilot.entity.User;
import com.preppilot.service.AssessmentService;
import com.preppilot.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final AuthService authService;

    public AssessmentController(AssessmentService assessmentService, AuthService authService) {
        this.assessmentService = assessmentService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<Assessment>> getAssessments() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(assessmentService.getUserAssessments(user.getId()));
    }

    @PostMapping("/submit")
    public ResponseEntity<Assessment> submit(@RequestBody Map<String, Object> body) {
        User user = authService.getCurrentUser();
        String title = body.getOrDefault("title", "Practice Assessment").toString();
        String category = body.getOrDefault("category", "CODING").toString();
        String difficulty = body.getOrDefault("difficulty", "MEDIUM").toString();
        int score = Integer.parseInt(body.getOrDefault("score", 75).toString());
        int maxScore = Integer.parseInt(body.getOrDefault("maxScore", 100).toString());
        int timeTaken = Integer.parseInt(body.getOrDefault("timeTakenMinutes", 20).toString());
        String weakTopics = body.get("weakTopics") != null ? body.get("weakTopics").toString() : "";
        return ResponseEntity.ok(assessmentService.submitAssessment(
                user, title, category, difficulty, score, maxScore, timeTaken, weakTopics));
    }
}
