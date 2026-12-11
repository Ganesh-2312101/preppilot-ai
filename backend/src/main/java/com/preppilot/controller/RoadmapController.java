package com.preppilot.controller;

import com.preppilot.entity.RoadmapItem;
import com.preppilot.entity.User;
import com.preppilot.service.AuthService;
import com.preppilot.service.RoadmapService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roadmap")
public class RoadmapController {

    private final RoadmapService roadmapService;
    private final AuthService authService;

    public RoadmapController(RoadmapService roadmapService, AuthService authService) {
        this.roadmapService = roadmapService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<RoadmapItem>> getRoadmap() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(roadmapService.getUserRoadmap(user.getId()));
    }

    @PostMapping("/generate")
    public ResponseEntity<List<RoadmapItem>> generate(@RequestBody(required = false) Map<String, String> body) {
        User user = authService.getCurrentUser();
        String focus = body != null ? body.get("focus") : null;
        return ResponseEntity.ok(roadmapService.generatePersonalizedRoadmap(user, focus));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<RoadmapItem> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(roadmapService.updateStatus(user, id, body.get("status")));
    }
}
