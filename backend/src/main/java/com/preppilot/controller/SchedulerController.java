package com.preppilot.controller;

import com.preppilot.entity.ScheduledTask;
import com.preppilot.entity.User;
import com.preppilot.service.AuthService;
import com.preppilot.service.SchedulerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scheduler/tasks")
public class SchedulerController {

    private final SchedulerService schedulerService;
    private final AuthService authService;

    public SchedulerController(SchedulerService schedulerService, AuthService authService) {
        this.schedulerService = schedulerService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<ScheduledTask>> getTasks() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(schedulerService.getUserTasks(user.getId()));
    }

    @PostMapping("/{id}/run")
    public ResponseEntity<ScheduledTask> runNow(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(schedulerService.runTaskNow(user, id));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ScheduledTask> toggle(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(schedulerService.toggleTask(user, id, Boolean.TRUE.equals(body.get("enabled"))));
    }
}
