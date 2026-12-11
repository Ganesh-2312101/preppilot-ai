package com.preppilot.controller;

import com.preppilot.dto.AuthRequest;
import com.preppilot.dto.AuthResponse;
import com.preppilot.dto.RegisterRequest;
import com.preppilot.entity.User;
import com.preppilot.service.AuthService;
import com.preppilot.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final RoadmapService roadmapService;

    public AuthController(AuthService authService, RoadmapService roadmapService) {
        this.authService = authService;
        this.roadmapService = roadmapService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "PrepPilot AI"));
    }

    @PostMapping("/auth/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/auth/me")
    public ResponseEntity<AuthResponse> me() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(authService.toAuthResponse(null, user));
    }

    @PatchMapping("/auth/target-role")
    public ResponseEntity<AuthResponse> updateTargetRole(@RequestBody Map<String, String> body) {
        User user = authService.getCurrentUser();
        String role = body.getOrDefault("targetRole", user.getTargetRole());
        user.setTargetRole(role);
        String companies = switch (role) {
            case "Data Scientist / ML Engineer" -> "OpenAI, DeepMind, NVIDIA";
            case "DevOps / Cloud Engineer" -> "AWS, HashiCorp, Cloudflare";
            case "Product Manager" -> "Google, Meta, Stripe";
            case "Frontend Engineer" -> "Vercel, Figma, Airbnb";
            case "Full-Stack Developer" -> "Stripe, Linear, Shopify";
            case "Backend Engineer" -> "Uber, Netflix, Amazon";
            default -> "Google, Microsoft, Amazon";
        };
        user.setTargetCompanies(companies);
        AuthResponse updated = authService.updateUser(user);
        roadmapService.generatePersonalizedRoadmap(user, role);
        return ResponseEntity.ok(updated);
    }
}
