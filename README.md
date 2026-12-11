# PrepPilot AI — Adaptive Career & Placement Sidekick

Built for the **Vlinder AI Agent Hackathon (Track 2: Sidekick)**.

PrepPilot AI is an intelligent, memory-driven career and placement sidekick that understands student goals, asks clarification questions, generates personalized daily/weekly roadmaps, conducts coding/aptitude/technical assessments, runs AI-powered mock interviews, and adapts continuously based on user feedback.

## Tech Stack
- **Frontend:** React.js, Vite, Tailwind CSS, Recharts, Lucide Icons
- **Backend:** Java 21, Spring Boot 3.3.5, Spring Security + JWT, Spring Data JPA, Spring Scheduler
- **Database:** MySQL 8.0 (with H2 in-memory support for tests)
- **AI:** Google Gemini API (`gemini-2.5-flash`) with deterministic fallback

## Core Features
- **User Registration & Login:** JWT-secured authentication with user-level data isolation.
- **AI Sidekick Workspace:** Multi-session coaching with intelligent follow-up clarification questions, tool invocation badges, and agent reasoning.
- **Persistent Memory & Security Controls:** Stores goals, weaknesses, preferences, and feedback across sessions; includes memory pause/resume, individual deletion, and full purge.
- **Feedback-Based Adaptive Learning:** One-click feedback (`TOO_HARD`, `TOO_EASY`, `HELPFUL`) dynamically tunes pace (`LIGHT`, `BALANCED`, `INTENSIVE`) and rebalances the roadmap.
- **Personalized Roadmap:** Daily & weekly tasks with completion tracking and adaptation reasons.
- **Assessments & Mock Interviews:** Interactive diagnostics and Technical/Behavioral/System Design mock interviews with scoring.
- **Background Scheduler & Activity Logs:** Automated reminders/rebalancing (`@Scheduled`) and transparent tool execution logs.
- **Session 1 vs Session 5 Comparison:** Visualizes how persistent memory improves personalization from cold start to Session 5.

## Setup & Execution

### 1. Environment Variables
Copy `.env.example` to `.env` and set your MySQL credentials, JWT secret, and `GEMINI_API_KEY` (optional — falls back to deterministic agent reasoning if omitted).

### 2. Database
Run `database/schema.sql` in MySQL 8.0, or let Spring Boot auto-create tables (`ddl-auto: update`).

### 3. Backend (Spring Boot)
```bash
cd backend
mvn spring-boot:run
```
Backend runs on `http://localhost:8080`.
A demo student account is automatically seeded:
- **Email:** `alex@preppilot.ai`
- **Password:** `Demo@123`

### 4. Frontend (React + Vite)
```bash
cd frontend
npm install
npm run dev
```
Frontend runs on `http://localhost:5173`.

### 5. Running Tests
```bash
cd backend
mvn test
```
