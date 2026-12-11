package com.preppilot.controller;

import com.preppilot.entity.User;
import com.preppilot.entity.UserMemory;
import com.preppilot.service.AuthService;
import com.preppilot.service.MemoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/memory")
public class MemoryController {

    private final MemoryService memoryService;
    private final AuthService authService;

    public MemoryController(MemoryService memoryService, AuthService authService) {
        this.memoryService = memoryService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMemories() {
        User user = authService.getCurrentUser();
        List<UserMemory> memories = memoryService.getAllMemories(user.getId());
        return ResponseEntity.ok(Map.of(
                "memoryEnabled", Boolean.TRUE.equals(user.getMemoryEnabled()),
                "memories", memories
        ));
    }

    @PatchMapping("/toggle")
    public ResponseEntity<Map<String, Object>> toggleMemory(@RequestBody Map<String, Boolean> body) {
        User user = authService.getCurrentUser();
        boolean enabled = Boolean.TRUE.equals(body.get("enabled"));
        User updated = memoryService.toggleMemoryEnabled(user, enabled);
        return ResponseEntity.ok(Map.of("memoryEnabled", updated.getMemoryEnabled()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMemory(@PathVariable Long id) {
        User user = authService.getCurrentUser();
        memoryService.deleteMemory(user, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearAll() {
        User user = authService.getCurrentUser();
        memoryService.clearAllMemories(user);
        return ResponseEntity.noContent().build();
    }
}
