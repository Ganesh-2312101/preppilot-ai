package com.preppilot.repository;

import com.preppilot.entity.AgentActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AgentActivityLogRepository extends JpaRepository<AgentActivityLog, Long> {
    List<AgentActivityLog> findTop50ByUserIdOrderByCreatedAtDesc(Long userId);
    List<AgentActivityLog> findByUserIdOrderByCreatedAtDesc(Long userId);
}
