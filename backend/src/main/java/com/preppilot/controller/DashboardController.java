package com.preppilot.controller;

import com.preppilot.entity.AgentActivityLog;
import com.preppilot.entity.User;
import com.preppilot.service.AgentActivityService;
import com.preppilot.service.AuthService;
import com.preppilot.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AgentActivityService activityService;
    private final AuthService authService;

    public DashboardController(DashboardService dashboardService,
                               AgentActivityService activityService,
                               AuthService authService) {
        this.dashboardService = dashboardService;
        this.activityService = activityService;
        this.authService = authService;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> overview() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(dashboardService.getOverview(user));
    }

    @GetMapping("/comparison")
    public ResponseEntity<Map<String, Object>> comparison() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(dashboardService.getSessionComparison(user));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<AgentActivityLog>> logs() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(activityService.getUserLogs(user.getId()));
    }
}
