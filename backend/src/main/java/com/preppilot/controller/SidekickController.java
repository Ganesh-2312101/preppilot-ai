package com.preppilot.controller;

import com.preppilot.entity.ChatMessage;
import com.preppilot.entity.ChatSession;
import com.preppilot.entity.User;
import com.preppilot.service.AgentOrchestratorService;
import com.preppilot.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sidekick")
public class SidekickController {

    private final AgentOrchestratorService orchestratorService;
    private final AuthService authService;

    public SidekickController(AgentOrchestratorService orchestratorService, AuthService authService) {
        this.orchestratorService = orchestratorService;
        this.authService = authService;
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<ChatSession>> getSessions() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(orchestratorService.getUserSessions(user.getId()));
    }

    @PostMapping("/sessions")
    public ResponseEntity<ChatSession> createSession(@RequestBody(required = false) Map<String, String> body) {
        User user = authService.getCurrentUser();
        String title = body != null ? body.get("title") : null;
        return ResponseEntity.ok(orchestratorService.createSession(user, title));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ResponseEntity<List<ChatMessage>> getMessages(@PathVariable Long sessionId) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(orchestratorService.getSessionMessages(user, sessionId));
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatMessage> chat(@RequestBody Map<String, Object> body) {
        User user = authService.getCurrentUser();
        Long sessionId = Long.valueOf(body.get("sessionId").toString());
        String message = body.get("message").toString();
        return ResponseEntity.ok(orchestratorService.processUserMessage(user, sessionId, message));
    }
}
