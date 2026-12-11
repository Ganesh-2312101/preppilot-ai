package com.preppilot.repository;

import com.preppilot.entity.ScheduledTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ScheduledTaskRepository extends JpaRepository<ScheduledTask, Long> {
    List<ScheduledTask> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<ScheduledTask> findByStatus(String status);
    Optional<ScheduledTask> findByIdAndUserId(Long id, Long userId);
    List<ScheduledTask> findByStatusAndNextRunAtBefore(String status, java.time.Instant now);
}
