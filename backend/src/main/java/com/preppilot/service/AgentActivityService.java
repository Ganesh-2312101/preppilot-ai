package com.preppilot.service;

import com.preppilot.entity.AgentActivityLog;
import com.preppilot.entity.User;
import com.preppilot.repository.AgentActivityLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgentActivityService {

    private final AgentActivityLogRepository logRepository;

    public AgentActivityService(AgentActivityLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public AgentActivityLog log(User user, String toolName, String actionSummary, String outputSummary, String status) {
        AgentActivityLog entry = new AgentActivityLog();
        entry.setUserId(user.getId());
        entry.setToolName(toolName);
        entry.setActionSummary(actionSummary);
        entry.setOutputSummary(outputSummary);
        entry.setStatus(status != null ? status : "SUCCESS");
        return logRepository.save(entry);
    }

    public List<AgentActivityLog> getUserLogs(Long userId) {
        return logRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
