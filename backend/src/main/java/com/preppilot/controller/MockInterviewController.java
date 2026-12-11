package com.preppilot.controller;

import com.preppilot.entity.MockInterview;
import com.preppilot.entity.User;
import com.preppilot.service.AuthService;
import com.preppilot.service.MockInterviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
public class MockInterviewController {

    private final MockInterviewService interviewService;
    private final AuthService authService;

    public MockInterviewController(MockInterviewService interviewService, AuthService authService) {
        this.interviewService = interviewService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<MockInterview>> getInterviews() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(interviewService.getUserInterviews(user.getId()));
    }

    @PostMapping("/start")
    public ResponseEntity<MockInterview> start(@RequestBody(required = false) Map<String, String> body) {
        User user = authService.getCurrentUser();
        String type = body != null ? body.get("interviewType") : "TECHNICAL";
        return ResponseEntity.ok(interviewService.startInterview(user, type));
    }

    @PostMapping("/{id}/answer")
    public ResponseEntity<MockInterview> submitAnswer(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(interviewService.submitAnswer(user, id, body.get("answer")));
    }
}
