package com.preppilot.service;

import com.preppilot.entity.User;
import com.preppilot.entity.UserMemory;
import com.preppilot.exception.ResourceNotFoundException;
import com.preppilot.repository.UserMemoryRepository;
import com.preppilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemoryService {

    private final UserMemoryRepository memoryRepository;
    private final UserRepository userRepository;
    private final AgentActivityService activityService;

    public MemoryService(UserMemoryRepository memoryRepository,
                         UserRepository userRepository,
                         AgentActivityService activityService) {
        this.memoryRepository = memoryRepository;
        this.userRepository = userRepository;
        this.activityService = activityService;
    }

    public List<UserMemory> getAllMemories(Long userId) {
        return memoryRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    public List<UserMemory> getActiveMemories(Long userId) {
        return memoryRepository.findByUserIdAndIsActiveTrueOrderByConfidenceScoreDesc(userId);
    }

    @Transactional
    public UserMemory upsertMemory(User user, String type, String key, String value, double confidence, int sessionNumber) {
        if (!Boolean.TRUE.equals(user.getMemoryEnabled())) {
            return null;
        }
        UserMemory memory = memoryRepository.findByUserIdAndMemoryKey(user.getId(), key)
                .orElseGet(UserMemory::new);
        memory.setUserId(user.getId());
        memory.setMemoryType(type);
        memory.setMemoryKey(key);
        memory.setMemoryValue(value);
        memory.setConfidenceScore(confidence);
        memory.setSourceSession(sessionNumber);
        memory.setIsActive(true);
        UserMemory saved = memoryRepository.save(memory);

        activityService.log(
                user,
                "MEMORY_UPSERT",
                "Saved memory [" + type + "] " + key,
                "Extracted persistent context from session " + sessionNumber + " with confidence " + confidence,
                "SUCCESS"
        );
        return saved;
    }

    @Transactional
    public void deleteMemory(User user, Long memoryId) {
        UserMemory memory = memoryRepository.findById(memoryId)
                .filter(m -> m.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Memory not found"));
        memoryRepository.delete(memory);
        activityService.log(user, "MEMORY_DELETE", "Deleted memory: " + memory.getMemoryKey(),
                "User requested removal of stored memory", "SUCCESS");
    }

    @Transactional
    public User toggleMemoryEnabled(User user, boolean enabled) {
        user.setMemoryEnabled(enabled);
        User saved = userRepository.save(user);
        activityService.log(user, "SECURITY_CONTROL",
                "Persistent memory " + (enabled ? "ENABLED" : "DISABLED"),
                "User updated privacy & memory retention setting", "SUCCESS");
        return saved;
    }

    @Transactional
    public void clearAllMemories(User user) {
        memoryRepository.deleteByUserId(user.getId());
        activityService.log(user, "MEMORY_PURGE", "Cleared all persistent memories",
                "User executed full memory reset for privacy control", "SUCCESS");
    }
}
