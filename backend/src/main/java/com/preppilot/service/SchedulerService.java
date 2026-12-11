package com.preppilot.service;

import com.preppilot.entity.ScheduledTask;
import com.preppilot.entity.User;
import com.preppilot.exception.ResourceNotFoundException;
import com.preppilot.repository.ScheduledTaskRepository;
import com.preppilot.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SchedulerService {

    private final ScheduledTaskRepository taskRepository;
    private final UserRepository userRepository;
    private final AgentActivityService activityService;

    public SchedulerService(ScheduledTaskRepository taskRepository,
                            UserRepository userRepository,
                            AgentActivityService activityService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.activityService = activityService;
    }

    public List<ScheduledTask> getUserTasks(Long userId) {
        return taskRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void runDueTasks() {
        List<ScheduledTask> due = taskRepository.findByStatusAndNextRunAtBefore("ACTIVE", Instant.now());
        for (ScheduledTask task : due) {
            userRepository.findById(task.getUserId()).ifPresent(u -> executeTaskInternal(u, task));
        }
    }

    @Transactional
    public ScheduledTask runTaskNow(User user, Long taskId) {
        ScheduledTask task = taskRepository.findById(taskId)
                .filter(t -> t.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Scheduled task not found"));
        return executeTaskInternal(user, task);
    }

    @Transactional
    public ScheduledTask toggleTask(User user, Long taskId, boolean enabled) {
        ScheduledTask task = taskRepository.findById(taskId)
                .filter(t -> t.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Scheduled task not found"));
        task.setStatus(enabled ? "ACTIVE" : "PAUSED");
        return taskRepository.save(task);
    }

    private ScheduledTask executeTaskInternal(User user, ScheduledTask task) {
        task.setLastRunAt(Instant.now());
        task.setNextRunAt(Instant.now().plusSeconds(86400));
        String result = "Executed " + task.getTaskType() + " at " + Instant.now();
        task.setLastMessage(result);
        ScheduledTask saved = taskRepository.save(task);

        activityService.log(user, "BACKGROUND_SCHEDULER",
                "Ran scheduled task: " + task.getTaskName(),
                result, "SUCCESS");
        return saved;
    }
}
