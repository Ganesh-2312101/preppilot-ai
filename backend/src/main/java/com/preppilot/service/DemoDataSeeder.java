package com.preppilot.service;

import com.preppilot.entity.*;
import com.preppilot.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final UserMemoryRepository memoryRepository;
    private final RoadmapItemRepository roadmapRepository;
    private final AssessmentRepository assessmentRepository;
    private final MockInterviewRepository interviewRepository;
    private final UserFeedbackRepository feedbackRepository;
    private final ScheduledTaskRepository taskRepository;
    private final AgentActivityLogRepository logRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository,
                          ChatSessionRepository sessionRepository,
                          ChatMessageRepository messageRepository,
                          UserMemoryRepository memoryRepository,
                          RoadmapItemRepository roadmapRepository,
                          AssessmentRepository assessmentRepository,
                          MockInterviewRepository interviewRepository,
                          UserFeedbackRepository feedbackRepository,
                          ScheduledTaskRepository taskRepository,
                          AgentActivityLogRepository logRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.memoryRepository = memoryRepository;
        this.roadmapRepository = roadmapRepository;
        this.assessmentRepository = assessmentRepository;
        this.interviewRepository = interviewRepository;
        this.feedbackRepository = feedbackRepository;
        this.taskRepository = taskRepository;
        this.logRepository = logRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail("alex@preppilot.ai")) {
            return;
        }

        User alex = new User();
        alex.setFullName("Alex Rivera");
        alex.setEmail("alex@preppilot.ai");
        alex.setPasswordHash(passwordEncoder.encode("Demo@123"));
        alex.setTargetRole("Software Engineer");
        alex.setTargetCompanies("Google, Microsoft, Amazon");
        alex.setExperienceLevel("Final Year B.Tech Student");
        alex.setWeeklyHours(18);
        alex.setPreferredPace("INTENSIVE");
        alex.setMemoryEnabled(true);
        alex = userRepository.save(alex);

        // Session 1
        ChatSession s1 = new ChatSession();
        s1.setUserId(alex.getId());
        s1.setSessionNumber(1);
        s1.setTitle("Session 1 - Initial Placement Discovery");
        s1.setSummary("Cold start discovery & baseline goal setting");
        s1.setAdaptationNote("Asked 3 clarification questions");
        s1 = sessionRepository.save(s1);

        ChatMessage s1u = new ChatMessage();
        s1u.setSessionId(s1.getId());
        s1u.setSender("USER");
        s1u.setContent("I want to prepare for Software Engineer placements.");
        messageRepository.save(s1u);

        ChatMessage s1a = new ChatMessage();
        s1a.setSessionId(s1.getId());
        s1a.setSender("AGENT");
        s1a.setContent("Welcome to PrepPilot AI! Before I build your roadmap, I need a few details to personalize your plan.");
        s1a.setClarificationQuestions("[\"How many weeks until your target interviews?\",\"Which topic feels weakest right now?\",\"Do you prefer 45-min light drills or 90-min intensive sets?\"]");
        s1a.setAgentReasoning("Cold start: 0 memories available. Triggered clarification flow.");
        s1a.setToolInvoked("CONTEXT_PLANNER");
        messageRepository.save(s1a);

        // Session 5
        ChatSession s5 = new ChatSession();
        s5.setUserId(alex.getId());
        s5.setSessionNumber(5);
        s5.setTitle("Session 5 - Adaptive DP & System Design Sprint");
        s5.setSummary("Memory-driven coaching using 4 prior sessions & feedback");
        s5.setAdaptationNote("Loaded 4 persistent memories; tuned to INTENSIVE pace");
        s5 = sessionRepository.save(s5);

        ChatMessage s5u = new ChatMessage();
        s5u.setSessionId(s5.getId());
        s5u.setSender("USER");
        s5u.setContent("What should I focus on today?");
        messageRepository.save(s5u);

        ChatMessage s5a = new ChatMessage();
        s5a.setSessionId(s5.getId());
        s5a.setSender("AGENT");
        s5a.setContent("Based on your **62% score** in last week's DP assessment and your **INTENSIVE** pace preference, today's top priority is **1D/2D Dynamic Programming state transitions** (90 mins), followed by a 30-min System Design rate-limiter drill for Google/Amazon.");
        s5a.setClarificationQuestions("[]");
        s5a.setAgentReasoning("Recalled 4 persistent memories (weakness: Dynamic Programming, pace: INTENSIVE, target: Google/Microsoft/Amazon).");
        s5a.setToolInvoked("ROADMAP_GENERATOR");
        messageRepository.save(s5a);

        // Memories
        memoryRepository.saveAll(List.of(
                createMemory(alex, "GOAL", "primary_goal", "Software Engineer at Google, Microsoft, Amazon", 0.96, 1),
                createMemory(alex, "WEAKNESS", "weakness_area", "Dynamic Programming & Graph Shortest Paths", 0.92, 2),
                createMemory(alex, "PREFERENCE", "learning_pace", "INTENSIVE (90-min deep blocks)", 0.90, 3),
                createMemory(alex, "FEEDBACK", "latest_feedback_too_easy", "Upgraded DSA difficulty to HARD/INTENSIVE", 0.94, 4)
        ));

        // Roadmap
        roadmapRepository.saveAll(List.of(
                createRoadmap(alex, 1, 1, "Sliding Window & Two Pointers", "4 medium-hard LeetCode patterns", "DSA", 90, "HARD", "COMPLETED", "Baseline mastery"),
                createRoadmap(alex, 1, 2, "Trees, BFS/DFS & LCA", "Binary tree recursion & level-order", "DSA", 90, "HARD", "COMPLETED", "Core Google pattern"),
                createRoadmap(alex, 1, 3, "Dynamic Programming: Knapsack & LIS", "Targeted drill for weakness area", "DSA", 90, "HARD", "IN_PROGRESS", "Adapted from Session 2 weakness"),
                createRoadmap(alex, 1, 4, "Quantitative Aptitude & Probability", "Timed 25-min OA sprint", "APTITUDE", 45, "MEDIUM", "PENDING", "OA readiness"),
                createRoadmap(alex, 2, 1, "System Design: Rate Limiter & Cache", "Distributed systems & Redis", "SYSTEM_DESIGN", 90, "HARD", "PENDING", "Target role alignment")
        ));

        // Assessments
        Assessment a1 = new Assessment();
        a1.setUserId(alex.getId());
        a1.setTitle("DSA Diagnostic: Arrays & DP");
        a1.setCategory("CODING");
        a1.setDifficulty("MEDIUM");
        a1.setScore(62);
        a1.setMaxScore(100);
        a1.setAccuracyPercent(62.0);
        a1.setTimeTakenMinutes(35);
        a1.setWeakTopics("Dynamic Programming");
        a1.setFeedbackSummary("Strong on Arrays (90%), needs reinforcement on DP state transitions.");
        assessmentRepository.save(a1);

        Assessment a2 = new Assessment();
        a2.setUserId(alex.getId());
        a2.setTitle("Quantitative Aptitude & Logic");
        a2.setCategory("APTITUDE");
        a2.setDifficulty("MEDIUM");
        a2.setScore(84);
        a2.setMaxScore(100);
        a2.setAccuracyPercent(84.0);
        a2.setTimeTakenMinutes(22);
        a2.setWeakTopics("Permutations");
        a2.setFeedbackSummary("Great speed and accuracy! Ready for company-specific OAs.");
        assessmentRepository.save(a2);

        // Mock Interview
        MockInterview mi = new MockInterview();
        mi.setUserId(alex.getId());
        mi.setRoleFocus("Software Engineer");
        mi.setInterviewType("TECHNICAL");
        mi.setQuestion("How would you design an LRU Cache with O(1) get and put operations?");
        mi.setUserAnswer("I would combine a HashMap for O(1) key lookup with a Doubly Linked List to maintain recency order and evict the tail in O(1) time.");
        mi.setAiFeedback("Excellent data structure choice and complexity analysis. Mention thread-safety for bonus points.");
        mi.setCommunicationScore(88);
        mi.setTechnicalScore(91);
        mi.setOverallScore(90);
        interviewRepository.save(mi);

        // Feedback
        UserFeedback fb = new UserFeedback();
        fb.setUserId(alex.getId());
        fb.setSessionId(s1.getId());
        fb.setFeedbackType("TOO_EASY");
        fb.setComment("The initial array problems were too easy, please increase difficulty.");
        fb.setAdaptationApplied("Upgraded roadmap difficulty to HARD/INTENSIVE (90 min) with advanced patterns.");
        feedbackRepository.save(fb);

        // Scheduled Tasks
        ScheduledTask t1 = new ScheduledTask();
        t1.setUserId(alex.getId());
        t1.setTaskName("Daily Prep & DSA Reminder");
        t1.setTaskType("DAILY_REMINDER");
        t1.setCronExpression("0 0 9 * * *");
        t1.setStatus("ACTIVE");
        t1.setLastRunAt(Instant.now().minusSeconds(21600));
        t1.setNextRunAt(Instant.now().plusSeconds(64800));
        t1.setLastMessage("Sent daily DP & System Design reminder");
        taskRepository.save(t1);

        ScheduledTask t2 = new ScheduledTask();
        t2.setUserId(alex.getId());
        t2.setTaskName("Weekly Roadmap Rebalance");
        t2.setTaskType("ROADMAP_REBALANCE");
        t2.setCronExpression("0 0 20 * * SUN");
        t2.setStatus("ACTIVE");
        t2.setLastRunAt(Instant.now().minusSeconds(172800));
        t2.setNextRunAt(Instant.now().plusSeconds(432000));
        t2.setLastMessage("Rebalanced Week 1-2 based on 62% DP diagnostic");
        taskRepository.save(t2);

        // Activity Logs
        logRepository.saveAll(List.of(
                createLog(alex, "CONTEXT_PLANNER", "Initialized Session 1 discovery", "Asked 3 clarification questions", "SUCCESS"),
                createLog(alex, "ASSESSMENT_EVALUATOR", "Evaluated DSA Diagnostic (62/100)", "Detected weakness: Dynamic Programming", "SUCCESS"),
                createLog(alex, "ADAPTIVE_LEARNER", "Applied feedback [TOO_EASY]", "Upgraded pace to INTENSIVE", "SUCCESS"),
                createLog(alex, "ROADMAP_GENERATOR", "Generated 5 personalized tasks", "Prioritized DP & System Design", "SUCCESS")
        ));
    }

    private UserMemory createMemory(User u, String type, String key, String val, double conf, int sess) {
        UserMemory m = new UserMemory();
        m.setUserId(u.getId());
        m.setMemoryType(type);
        m.setMemoryKey(key);
        m.setMemoryValue(val);
        m.setConfidenceScore(conf);
        m.setSourceSession(sess);
        m.setIsActive(true);
        return m;
    }

    private RoadmapItem createRoadmap(User u, int w, int d, String title, String desc, String cat,
                                      int min, String diff, String status, String reason) {
        RoadmapItem r = new RoadmapItem();
        r.setUserId(u.getId());
        r.setWeekNumber(w);
        r.setDayNumber(d);
        r.setTitle(title);
        r.setDescription(desc);
        r.setCategory(cat);
        r.setEstimatedMinutes(min);
        r.setDifficulty(diff);
        r.setStatus(status);
        r.setAdaptedReason(reason);
        return r;
    }

    private AgentActivityLog createLog(User u, String tool, String summary, String outputSummary, String status) {
        AgentActivityLog l = new AgentActivityLog();
        l.setUserId(u.getId());
        l.setToolName(tool);
        l.setActionSummary(summary);
        l.setOutputSummary(outputSummary);
        l.setStatus(status);
        return l;
    }
}
