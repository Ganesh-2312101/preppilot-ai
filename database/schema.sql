-- PrepPilot AI - MySQL 8.0 Schema
CREATE DATABASE IF NOT EXISTS preppilot_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE preppilot_ai;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    target_role VARCHAR(120) DEFAULT 'Software Engineer',
    target_companies VARCHAR(255) DEFAULT 'Google, Microsoft, Amazon',
    experience_level VARCHAR(60) DEFAULT 'Final Year Student',
    weekly_hours INT DEFAULT 15,
    preferred_pace VARCHAR(40) DEFAULT 'BALANCED',
    memory_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS chat_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    session_number INT NOT NULL DEFAULT 1,
    title VARCHAR(200) NOT NULL,
    summary TEXT,
    adaptation_note TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    sender VARCHAR(20) NOT NULL, -- USER, AGENT
    content TEXT NOT NULL,
    clarification_questions JSON,
    agent_reasoning TEXT,
    tool_invoked VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES chat_sessions(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_memories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    memory_type VARCHAR(50) NOT NULL, -- GOAL, WEAKNESS, PREFERENCE, FEEDBACK, MILESTONE
    memory_key VARCHAR(120) NOT NULL,
    memory_value TEXT NOT NULL,
    confidence_score DOUBLE DEFAULT 0.85,
    source_session INT DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS roadmap_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    week_number INT NOT NULL,
    day_number INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(60) NOT NULL, -- DSA, SYSTEM_DESIGN, APTITUDE, CORE_CS, MOCK_INTERVIEW
    estimated_minutes INT DEFAULT 60,
    difficulty VARCHAR(30) DEFAULT 'MEDIUM',
    status VARCHAR(30) DEFAULT 'PENDING', -- PENDING, IN_PROGRESS, COMPLETED
    adapted_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS assessments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(60) NOT NULL, -- CODING, APTITUDE, TECHNICAL
    difficulty VARCHAR(30) DEFAULT 'MEDIUM',
    score INT,
    max_score INT DEFAULT 100,
    accuracy_percent DOUBLE,
    time_taken_minutes INT,
    weak_topics VARCHAR(255),
    feedback_summary TEXT,
    status VARCHAR(30) DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS mock_interviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_focus VARCHAR(120) NOT NULL,
    interview_type VARCHAR(60) NOT NULL, -- TECHNICAL, BEHAVIORAL, SYSTEM_DESIGN
    question TEXT NOT NULL,
    user_answer TEXT,
    ai_feedback TEXT,
    communication_score INT,
    technical_score INT,
    overall_score INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    session_id BIGINT,
    feedback_type VARCHAR(50) NOT NULL, -- TOO_HARD, TOO_EASY, MORE_PRACTICE, PACE_ADJUST, HELPFUL
    comment TEXT,
    adaptation_applied TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS scheduled_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    task_name VARCHAR(160) NOT NULL,
    task_type VARCHAR(60) NOT NULL, -- DAILY_REMINDER, ASSESSMENT_NUDGE, ROADMAP_REBALANCE, WEEKLY_DIGEST
    cron_expression VARCHAR(80) DEFAULT '0 0 9 * * *',
    next_run_at TIMESTAMP NULL,
    last_run_at TIMESTAMP NULL,
    status VARCHAR(30) DEFAULT 'ACTIVE', -- ACTIVE, PAUSED
    last_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS agent_activity_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    tool_name VARCHAR(100) NOT NULL,
    action_summary VARCHAR(255) NOT NULL,
    input_payload TEXT,
    output_summary TEXT,
    execution_ms BIGINT DEFAULT 0,
    status VARCHAR(30) DEFAULT 'SUCCESS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
