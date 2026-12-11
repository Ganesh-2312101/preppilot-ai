package com.preppilot.service;

import com.preppilot.entity.RoadmapItem;
import com.preppilot.entity.User;
import com.preppilot.entity.UserMemory;
import com.preppilot.exception.ResourceNotFoundException;
import com.preppilot.repository.RoadmapItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoadmapService {

    private final RoadmapItemRepository roadmapRepository;
    private final MemoryService memoryService;
    private final AgentActivityService activityService;

    public RoadmapService(RoadmapItemRepository roadmapRepository,
                          MemoryService memoryService,
                          AgentActivityService activityService) {
        this.roadmapRepository = roadmapRepository;
        this.memoryService = memoryService;
        this.activityService = activityService;
    }

    public List<RoadmapItem> getUserRoadmap(Long userId) {
        return roadmapRepository.findByUserIdOrderByWeekNumberAscDayNumberAsc(userId);
    }

    @Transactional
    public List<RoadmapItem> generatePersonalizedRoadmap(User user, String focusOverride) {
        List<UserMemory> memories = memoryService.getActiveMemories(user.getId());
        String weakTopic = memories.stream()
                .filter(m -> "WEAKNESS".equals(m.getMemoryType()))
                .map(UserMemory::getMemoryValue)
                .findFirst()
                .orElse("Dynamic Programming & Graphs");

        String pace = user.getPreferredPace() != null ? user.getPreferredPace() : "BALANCED";
        String difficulty = "INTENSIVE".equals(pace) ? "HARD" : ("LIGHT".equals(pace) ? "EASY" : "MEDIUM");
        int baseMinutes = "INTENSIVE".equals(pace) ? 90 : ("LIGHT".equals(pace) ? 45 : 60);

        // Clear pending items before regenerating
        List<RoadmapItem> existing = roadmapRepository.findByUserIdOrderByWeekNumberAscDayNumberAsc(user.getId());
        existing.stream()
                .filter(item -> "PENDING".equals(item.getStatus()))
                .forEach(roadmapRepository::delete);

        List<RoadmapItem> created = new ArrayList<>();
        String focus = (focusOverride != null && !focusOverride.isBlank()) ? focusOverride : user.getTargetRole();

        created.add(createItem(user, 1, 1, "Arrays, Sliding Window & Two Pointers",
                "Solve 4 curated problems targeting " + user.getTargetCompanies() + " patterns.",
                "DSA", baseMinutes, difficulty, "Tailored for " + focus));
        created.add(createItem(user, 1, 2, "Trees, BFS/DFS & Recursion Mastery",
                "Practice binary tree traversals and lowest common ancestor.",
                "DSA", baseMinutes, difficulty, "Core interview frequency"));
        created.add(createItem(user, 1, 3, "Targeted Weakness: " + weakTopic,
                "Deep-dive guided practice based on your persistent memory profile.",
                "DSA", baseMinutes + 15, difficulty, "Adapted from memory: " + weakTopic));
        created.add(createItem(user, 1, 4, "Quantitative Aptitude & Probability Sprint",
                "Timed 25-minute aptitude drill for online assessments.",
                "APTITUDE", 45, "MEDIUM", "OA readiness"));
        created.add(createItem(user, 1, 5, "OS, DBMS & Computer Networks Rapid Review",
                "Indexing, ACID transactions, deadlocks, and TCP/HTTP internals.",
                "CORE_CS", baseMinutes, "MEDIUM", "Technical round fundamentals"));
        created.add(createItem(user, 2, 1, "System Design: URL Shortener & Rate Limiter",
                "Design scalable APIs, caching, and database partitioning.",
                "SYSTEM_DESIGN", baseMinutes, difficulty, "Role alignment: " + focus));
        created.add(createItem(user, 2, 2, "AI Mock Interview: Behavioral + Technical",
                "Full 30-minute simulated interview with STAR method evaluation.",
                "MOCK_INTERVIEW", 45, difficulty, "Builds confidence & communication"));

        List<RoadmapItem> saved = roadmapRepository.saveAll(created);
        activityService.log(user, "ROADMAP_GENERATOR",
                "Generated " + saved.size() + " personalized roadmap tasks",
                "Used pace=" + pace + ", targetRole=" + focus + ", weakness=" + weakTopic,
                "SUCCESS");
        return saved;
    }

    @Transactional
    public RoadmapItem updateStatus(User user, Long itemId, String status) {
        RoadmapItem item = roadmapRepository.findById(itemId)
                .filter(r -> r.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap item not found"));
        item.setStatus(status);
        RoadmapItem saved = roadmapRepository.save(item);
        activityService.log(user, "ROADMAP_PROGRESS",
                "Updated '" + item.getTitle() + "' to " + status,
                "Tracking daily execution progress", "SUCCESS");
        return saved;
    }

    private RoadmapItem createItem(User user, int week, int day, String title, String desc,
                                   String category, int minutes, String difficulty, String reason) {
        RoadmapItem item = new RoadmapItem();
        item.setUserId(user.getId());
        item.setWeekNumber(week);
        item.setDayNumber(day);
        item.setTitle(title);
        item.setDescription(desc);
        item.setCategory(category);
        item.setEstimatedMinutes(minutes);
        item.setDifficulty(difficulty);
        item.setStatus("PENDING");
        item.setAdaptedReason(reason);
        return item;
    }
}
