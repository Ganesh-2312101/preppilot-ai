package com.preppilot.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.preppilot.entity.ChatMessage;
import com.preppilot.entity.ChatSession;
import com.preppilot.entity.User;
import com.preppilot.entity.UserMemory;
import com.preppilot.exception.ResourceNotFoundException;
import com.preppilot.repository.ChatMessageRepository;
import com.preppilot.repository.ChatSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgentOrchestratorService {

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final MemoryService memoryService;
    private final GeminiService geminiService;
    private final AgentActivityService activityService;
    private final RoadmapService roadmapService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AgentOrchestratorService(ChatSessionRepository sessionRepository,
                                    ChatMessageRepository messageRepository,
                                    MemoryService memoryService,
                                    GeminiService geminiService,
                                    AgentActivityService activityService,
                                    RoadmapService roadmapService) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.memoryService = memoryService;
        this.geminiService = geminiService;
        this.activityService = activityService;
        this.roadmapService = roadmapService;
    }

    public List<ChatSession> getUserSessions(Long userId) {
        return sessionRepository.findByUserIdOrderBySessionNumberDesc(userId);
    }

    public List<ChatMessage> getSessionMessages(User user, Long sessionId) {
        ChatSession session = sessionRepository.findById(sessionId)
                .filter(s -> s.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Chat session not found"));
        return messageRepository.findBySessionIdOrderByCreatedAtAsc(session.getId());
    }

    @Transactional
    public ChatSession createSession(User user, String title) {
        List<ChatSession> existing = sessionRepository.findByUserIdOrderBySessionNumberDesc(user.getId());
        int nextNum = existing.isEmpty() ? 1 : existing.get(0).getSessionNumber() + 1;

        ChatSession session = new ChatSession();
        session.setUserId(user.getId());
        session.setSessionNumber(nextNum);
        session.setTitle(title != null && !title.isBlank() ? title : "Session " + nextNum + " - Career Strategy");
        session.setSummary("Active coaching session");
        session.setAdaptationNote(nextNum > 1 ? "Loaded " + memoryService.getActiveMemories(user.getId()).size() + " persistent memories" : "Initial discovery session");
        return sessionRepository.save(session);
    }

    @Transactional
    public ChatMessage processUserMessage(User user, Long sessionId, String userContent) {
        ChatSession session = sessionRepository.findById(sessionId)
                .filter(s -> s.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Chat session not found"));

        ChatMessage userMsg = new ChatMessage();
        userMsg.setSessionId(session.getId());
        userMsg.setSender("USER");
        userMsg.setContent(userContent);
        messageRepository.save(userMsg);

        // Extract & persist memories from user message
        extractMemoriesFromInput(user, userContent, session.getSessionNumber());

        List<UserMemory> activeMemories = memoryService.getActiveMemories(user.getId());
        String memoryContext = activeMemories.stream()
                .map(m -> "- [" + m.getMemoryType() + "] " + m.getMemoryKey() + ": " + m.getMemoryValue())
                .collect(Collectors.joining("\n"));

        List<String> clarifications = buildClarificationQuestions(user, userContent, activeMemories);
        String toolInvoked = determineTool(userContent);

        if ("ROADMAP_GENERATOR".equals(toolInvoked)) {
            roadmapService.generatePersonalizedRoadmap(user, null);
        }

        String systemPrompt = "You are PrepPilot AI, an adaptive career & placement sidekick. " +
                "Student Profile: Role=" + user.getTargetRole() + ", Companies=" + user.getTargetCompanies() +
                ", Level=" + user.getExperienceLevel() + ", WeeklyHours=" + user.getWeeklyHours() +
                ", Pace=" + user.getPreferredPace() + ".\n" +
                "Persistent Memory:\n" + (memoryContext.isBlank() ? "None yet." : memoryContext) + "\n" +
                "Be concise, actionable, and reference their past weaknesses/preferences when relevant.";

        String aiReply = geminiService.generateContent(systemPrompt, userContent);
        String reasoning;
        if (aiReply == null || aiReply.isBlank()) {
            aiReply = buildDeterministicReply(user, userContent, activeMemories, toolInvoked, clarifications);
            reasoning = "Synthesized response using persistent memory (" + activeMemories.size() + " facts) and rule-based planner";
        } else {
            reasoning = "Generated via Gemini API with " + activeMemories.size() + " injected memory facts";
        }

        ChatMessage agentMsg = new ChatMessage();
        agentMsg.setSessionId(session.getId());
        agentMsg.setSender("AGENT");
        agentMsg.setContent(aiReply);
        agentMsg.setAgentReasoning(reasoning);
        agentMsg.setToolInvoked(toolInvoked);
        try {
            agentMsg.setClarificationQuestions(objectMapper.writeValueAsString(clarifications));
        } catch (Exception e) {
            agentMsg.setClarificationQuestions("[]");
        }

        activityService.log(user, toolInvoked,
                "Processed sidekick turn in Session " + session.getSessionNumber(),
                reasoning, "SUCCESS");

        return messageRepository.save(agentMsg);
    }

    private void extractMemoriesFromInput(User user, String text, int sessionNum) {
        String lower = text.toLowerCase();
        if (lower.contains("weak") || lower.contains("struggle") || lower.contains("hard") || lower.contains("difficult")) {
            String topic = lower.contains("dp") || lower.contains("dynamic") ? "Dynamic Programming"
                    : lower.contains("graph") ? "Graph Algorithms"
                    : lower.contains("system") ? "System Design"
                    : lower.contains("sql") || lower.contains("dbms") ? "DBMS & SQL"
                    : "Complex Problem Solving";
            memoryService.upsertMemory(user, "WEAKNESS", "weakness_area", topic, 0.92, sessionNum);
        }
        if (lower.contains("prefer") || lower.contains("pace") || lower.contains("fast") || lower.contains("slow")) {
            String pace = lower.contains("fast") || lower.contains("intensive") ? "INTENSIVE" : "BALANCED";
            memoryService.upsertMemory(user, "PREFERENCE", "learning_pace", pace, 0.88, sessionNum);
        }
        if (lower.contains("goal") || lower.contains("target") || lower.contains("crack") || lower.contains("prepare")) {
            memoryService.upsertMemory(user, "GOAL", "primary_goal",
                    "Target " + user.getTargetRole() + " at " + user.getTargetCompanies(), 0.95, sessionNum);
        }
    }

    private List<String> buildClarificationQuestions(User user, String content, List<UserMemory> memories) {
        List<String> questions = new ArrayList<>();
        String lower = content.toLowerCase();
        if (memories.isEmpty() || lower.contains("plan") || lower.contains("start") || lower.contains("help")) {
            questions.add("How many weeks do you have until your target placement interviews?");
            questions.add("Which topic feels weakest right now: Dynamic Programming, Graphs, System Design, or Core CS?");
            questions.add("Do you prefer 45-min light daily drills or 90-min intensive problem sets?");
        } else if (lower.contains("interview")) {
            questions.add("Should we focus this mock interview on DSA coding, System Design, or Behavioral STAR?");
        }
        return questions;
    }

    private String determineTool(String content) {
        String lower = content.toLowerCase();
        if (lower.contains("roadmap") || lower.contains("plan") || lower.contains("schedule")) {
            return "ROADMAP_GENERATOR";
        }
        if (lower.contains("assess") || lower.contains("quiz") || lower.contains("test")) {
            return "ASSESSMENT_ENGINE";
        }
        if (lower.contains("interview") || lower.contains("mock")) {
            return "MOCK_INTERVIEWER";
        }
        return "CONTEXT_PLANNER";
    }

    private String buildDeterministicReply(User user, String userContent, List<UserMemory> memories,
                                           String toolInvoked, List<String> clarifications) {
        StringBuilder sb = new StringBuilder();
        sb.append("I've analyzed your request for **").append(user.getTargetRole()).append("** (")
          .append(user.getTargetCompanies()).append(").\n\n");

        if (!memories.isEmpty()) {
            sb.append("**Recalling your persistent context:**\n");
            memories.stream().limit(3).forEach(m ->
                    sb.append("- ").append(m.getMemoryKey()).append(": ").append(m.getMemoryValue()).append("\n"));
            sb.append("\n");
        }

        if ("ROADMAP_GENERATOR".equals(toolInvoked)) {
            sb.append("I have updated your personalized preparation roadmap with ").append(user.getPreferredPace())
              .append(" pacing (").append(user.getWeeklyHours()).append(" hrs/week). Check the **Roadmap** tab to track your daily tasks.\n\n");
        } else if ("ASSESSMENT_ENGINE".equals(toolInvoked)) {
            sb.append("I recommend taking a targeted diagnostic assessment in the **Assessments** tab so I can calibrate your weak topics.\n\n");
        } else if ("MOCK_INTERVIEWER".equals(toolInvoked)) {
            sb.append("Let's sharpen your interview delivery. Head to **Mock Interviews** to practice a role-specific question with instant STAR & technical scoring.\n\n");
        } else {
            sb.append("Based on your current trajectory, focusing on structured pattern recognition and timed drills will give you the highest ROI this week.\n\n");
        }

        if (!clarifications.isEmpty()) {
            sb.append("To tailor this further, please clarify:\n");
            for (int i = 0; i < clarifications.size(); i++) {
                sb.append(i + 1).append(". ").append(clarifications.get(i)).append("\n");
            }
        }
        return sb.toString();
    }
}
