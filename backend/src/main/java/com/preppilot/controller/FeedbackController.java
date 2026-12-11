package com.preppilot.controller;

import com.preppilot.entity.User;
import com.preppilot.entity.UserFeedback;
import com.preppilot.service.AuthService;
import com.preppilot.service.FeedbackService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final AuthService authService;

    public FeedbackController(FeedbackService feedbackService, AuthService authService) {
        this.feedbackService = feedbackService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<UserFeedback>> getFeedback() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(feedbackService.getUserFeedback(user.getId()));
    }

    @PostMapping
    public ResponseEntity<UserFeedback> submit(@RequestBody Map<String, Object> body) {
        User user = authService.getCurrentUser();
        Long sessionId = body.get("sessionId") != null ? Long.valueOf(body.get("sessionId").toString()) : null;
        String feedbackType = body.getOrDefault("feedbackType", "HELPFUL").toString();
        String comment = body.get("comment") != null ? body.get("comment").toString() : "";
        return ResponseEntity.ok(feedbackService.submitFeedback(user, sessionId, feedbackType, comment));
    }
}
