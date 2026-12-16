# InterviewIQ – Mock Interview & Technical Skill Assessment Platform

InterviewIQ is a full-stack web application built with **Java 21, Spring Boot 3, PostgreSQL, Flyway, and Vanilla HTML/CSS/JavaScript**. It helps students and job seekers prepare for technical interviews through role-based timed mock interviews, transparent rule-based answer evaluation, PostgreSQL-backed skill-gap analytics, and personalized learning roadmaps.

---

## Key Features

- **Secure User Authentication:** Registration, login, logout, BCrypt password hashing, and session-based Spring Security protecting both pages and REST endpoints.
- **Database-Driven Dashboard:** Displays total completed interviews, average score, readiness indicator, strongest/weakest topics, pending roadmap tasks, and recent activity.
- **Technical Question Bank (80 Seeded Questions):** Covers **Java Developer**, **Software Developer**, **Data Scientist**, and **AI/ML Engineer** across **16 topics** (Java Fundamentals, OOP, Collections, Exception Handling, SQL, DBMS, DSA, HTML, CSS, JavaScript, REST APIs, Spring Boot, Software Engineering, Python & Data Analysis, Statistics & Probability, Machine Learning & AI) with Beginner, Intermediate, and Advanced difficulty levels.
- **Timed Mock Interview Engine:** Random question selection by role/topics/difficulty, server-persisted question order, debounced auto-save to PostgreSQL, refresh-safe server-synced countdown timer, duplicate-submission prevention, and automatic submission on timeout.
- **Rule-Based Answer Evaluator:** Transparent scoring rubric (`0–10`) evaluating Expected Concept Coverage (`0–5`), Domain Keywords (`0–2`), Answer Completeness (`0–1.5`), and Clarity (`0–1.5`), with anti-keyword-stuffing protection and an `AnswerEvaluator` strategy interface ready for future Gemini API integration.
- **Results & Interview History:** Question-by-question breakdown (submitted answer, strengths, missing concepts, feedback summary, suggested model answer) and filterable interview history.
- **Skill-Gap Analysis & Charts:** SQL/JPA aggregation (`AVG`, `COUNT`, `MAX`, `MIN`) classifying Strong Topics, Weak Topics, and Insufficient Attempts, visualized with Chart.js.
- **Personalized Learning Roadmap:** Automatically generates prioritized study recommendations (`HIGH`, `MEDIUM`, `LOW`) for weak topics (`< 6.5/10`) with persistent status tracking (`To Do`, `In Progress`, `Completed`).

---

## Technology Stack

- **Backend:** Java 21, Spring Boot 3.4.2, Spring Web, Spring Data JPA, Spring Security, Bean Validation
- **Database:** PostgreSQL, Flyway Migrations
- **Frontend:** HTML5, CSS3, Vanilla ES6+ JavaScript, Fetch API, Chart.js (via CDN with graceful CSS fallback)
- **Testing:** JUnit 5, Mockito, Spring Boot Test (`MockMvc`)
- **Tools:** Maven, Git, Postman

---

## Architecture Overview

```text
+----------------------------------------------------+
|   Browser (HTML5 / CSS3 / Vanilla JS + Fetch API)  |
|   Served from src/main/resources/static            |
+-------------------------+--------------------------+
                          | Same-Origin REST (JSON + HttpSession Cookie)
                          v
+----------------------------------------------------+
|   Spring Boot 3 Backend                            |
|   Controllers -> Services -> Repositories          |
|   (SecurityFilterChain + GlobalExceptionHandler    |
|    + AnswerEvaluator Strategy)                     |
+-------------------------+--------------------------+
                          | Spring Data JPA / JDBC + Flyway
                          v
+----------------------------------------------------+
|   PostgreSQL Database                              |
|   users, topics, questions, interview_sessions,    |
|   interview_answers, answer_evaluations,           |
|   roadmap_items                                    |
+----------------------------------------------------+
```

---

## Folder Structure

```text
interviewiq/
├── pom.xml
├── .env.example
├── README.md
├── PROJECT_EXPLANATION.md
├── postman/
│   └── InterviewIQ.postman_collection.json
└── src/
    ├── main/
    │   ├── java/com/interviewiq/
    │   │   ├── InterviewIqApplication.java
    │   │   ├── config/          # Spring Security configuration
    │   │   ├── controller/      # REST controllers
    │   │   ├── dto/             # Request/Response records
    │   │   ├── entity/          # JPA entities and enums
    │   │   ├── evaluation/      # AnswerEvaluator & RuleBasedAnswerEvaluator
    │   │   ├── exception/       # Custom exceptions & GlobalExceptionHandler
    │   │   ├── repository/      # Spring Data JPA repositories & aggregations
    │   │   ├── security/        # AuthenticatedUser, UserDetailsService, SecurityUtils
    │   │   └── service/         # Business logic services
    │   └── resources/
    │       ├── application.yml
    │       ├── db/migration/    # Flyway V1 schema + V2 seed data
    │       └── static/          # Frontend HTML, CSS, and ES6 JS modules
    └── test/
        └── java/com/interviewiq/ # JUnit 5, Mockito & MockMvc tests
```

---

## Prerequisites & Database Setup

1. **Java 21+** (JDK 21 or JDK 23 verified)
2. **Apache Maven 3.9+** (`mvn`)
3. **PostgreSQL 15+**

Create the PostgreSQL database:

```sql
CREATE DATABASE interviewiq;
```

Set environment variables (in PowerShell before running):

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/interviewiq"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
```

Flyway automatically creates all 7 tables (`V1__init_schema.sql`) and seeds all 16 topics and 80 questions (`V2__seed_topics_and_questions.sql`) on application startup.

---

## Application Configuration (`application.yml`)

| Property | Env Variable | Default |
| :--- | :--- | :--- |
| `spring.datasource.url` | `DB_URL` | `jdbc:postgresql://localhost:5432/interviewiq` |
| `spring.datasource.username` | `DB_USERNAME` | `postgres` |
| `spring.datasource.password` | `DB_PASSWORD` | *(empty — must be provided via env var)* |
| `server.port` | `SERVER_PORT` | `8080` |

---

## How to Run the Application

```powershell
# 1. Navigate to the project root
cd interviewiq

# 2. Set PostgreSQL credentials
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"

# 3. Run unit & controller tests (uses included Maven Wrapper; no global Maven required)
.\mvnw.cmd test

# 4. Start the application
.\mvnw.cmd spring-boot:run
```

*(If you have Apache Maven installed globally, `mvn test` and `mvn spring-boot:run` also work. If your default `JAVA_HOME` points to JDK 17, point `JAVA_HOME` to JDK 21+ first, e.g. `$env:JAVA_HOME="C:\Program Files\Java\jdk-23"`.)*

Then open **`http://localhost:8080`** in your browser.

---

## API Endpoint Documentation

### Authentication & Profile
- `POST /api/auth/register` — Register a new user (`201 Created`)
- `POST /api/auth/login` — Authenticate and start HTTP session (`200 OK`)
- `POST /api/auth/logout` — Invalidate HTTP session (`200 OK`)
- `GET /api/auth/me` — Get current authenticated user profile (`200 OK`)
- `GET /api/profile` — Get profile settings
- `PUT /api/profile` — Update full name, target role, and preferred difficulty
- `PUT /api/profile/password` — Change password after verifying current password

### Question Bank
- `GET /api/question-bank/roles` — List supported roles
- `GET /api/question-bank/topics` — List topics with question counts
- `GET /api/question-bank/questions?role=&difficulty=&topicId=` — Browse filtered questions

### Mock Interviews & History
- `POST /api/interviews/start` — Create a timed interview session (`201 Created`)
- `GET /api/interviews/{sessionId}` — Fetch session state, questions, saved drafts, and remaining seconds
- `PUT /api/interviews/{sessionId}/answers/{questionId}` — Save/auto-save draft answer
- `POST /api/interviews/{sessionId}/submit` — Submit session, evaluate all answers, and sync roadmap
- `GET /api/interviews/{sessionId}/results` — Fetch detailed evaluation breakdown
- `GET /api/interviews/history?role=&difficulty=&status=` — Fetch user's interview history

### Dashboard, Analytics & Roadmap
- `GET /api/dashboard` — Fetch aggregated dashboard KPIs and recent sessions
- `GET /api/analytics/skills` — Fetch topic-wise aggregations and score trends
- `GET /api/roadmap` — Fetch user's personalized learning roadmap
- `POST /api/roadmap/sync` — Recalculate roadmap items from weak-topic scores
- `PATCH /api/roadmap/{itemId}/status` — Update roadmap item status (`TO_DO`, `IN_PROGRESS`, `COMPLETED`)

Import `postman/InterviewIQ.postman_collection.json` into Postman to test all endpoints directly.

---

## Testing Instructions

Run all automated JUnit 5, Mockito, and MockMvc tests:

```powershell
.\mvnw.cmd test
```

Test coverage includes:
- `RuleBasedAnswerEvaluatorTest` — Scoring rubric, missing concepts, blank answers, anti-keyword-stuffing, irrelevant essay cap.
- `AuthServiceTest` — Registration, BCrypt hashing, duplicate email handling, login session persistence.
- `QuestionBankServiceTest` — Topic counts and question filtering/mapping.
- `InterviewServiceTest` — Session creation, answer saving, evaluation & submission, duplicate-submission prevention, unauthorized access protection.
- `AnalyticsAndRoadmapServiceTest` — Strong/weak/insufficient classification and roadmap generation/status preservation.
- `SecurityAndControllerTest` — `401` protection on `/api/**`, Bean Validation error payloads, authenticated MockMvc request handling.

---

## Screenshots

*(Add screenshots of your running Dashboard, Live Interview Timer, Results Breakdown, Skill Analytics Charts, and Learning Roadmap here once launched locally.)*

---

## Known Limitations

- The initial `RuleBasedAnswerEvaluator` evaluates answers using concept matching, domain keyword coverage, structural length, and anti-stuffing rules rather than semantic deep reasoning from a live LLM.
- Chart.js loads from jsDelivr CDN when online; offline environments fall back automatically to pure CSS progress bars.

## Future Enhancements

- Plug in a `GeminiAnswerEvaluator` implementing the existing `AnswerEvaluator` interface for generative semantic feedback.
- Add code-editor execution sandboxes for live coding questions.
- Support PDF export of interview evaluation reports.
