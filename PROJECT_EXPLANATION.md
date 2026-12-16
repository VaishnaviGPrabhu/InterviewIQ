# InterviewIQ – Beginner-Friendly Project Explanation

This guide explains how **InterviewIQ** works from top to bottom so you can confidently present and defend every design choice in technical interviews.

---

## 1. How the Complete Application Works

InterviewIQ is a single deployable Spring Boot web application that serves both:
1. **The Frontend** (HTML, CSS, and JavaScript inside `src/main/resources/static/`).
2. **The Backend REST API** (Java controllers, business services, and PostgreSQL repositories).

Because both live on the same server (`http://localhost:8080`), the browser sends API requests with `fetch()` on the same origin, and Spring Security manages login sessions automatically using an HTTP-only `JSESSIONID` cookie.

---

## 2. What Each Major Package Does

- `com.interviewiq.entity`: Java classes mapped directly to PostgreSQL tables using JPA annotations (`@Entity`, `@Table`, `@ManyToOne`). For example, `InterviewSession` maps to `interview_sessions`.
- `com.interviewiq.repository`: Interfaces extending `JpaRepository`. Spring Data JPA automatically generates SQL queries for methods like `findByEmailIgnoreCase(...)` and runs custom `@Query` aggregations for analytics.
- `com.interviewiq.dto`: Immutable Java `record` classes used strictly for API inputs and outputs. Using DTOs prevents accidentally exposing sensitive database columns like `passwordHash`.
- `com.interviewiq.service`: Contains all business logic (user registration, random question selection, saving drafts, calculating scores, skill-gap classification, roadmap generation).
- `com.interviewiq.controller`: Thin HTTP entry points (`@RestController`) that validate incoming JSON (`@Valid`), read the logged-in user's ID from `SecurityUtils`, call a Service, and return JSON with the right HTTP status code (`200`, `201`, etc.).
- `com.interviewiq.evaluation`: Contains the `AnswerEvaluator` Strategy interface and `RuleBasedAnswerEvaluator`. Keeping evaluation behind an interface makes it easy to swap in a Gemini API evaluator later without changing `InterviewService`.
- `com.interviewiq.security`: Configures Spring Security (`SecurityConfig`), loads users from PostgreSQL (`CustomUserDetailsService`), and enforces BCrypt password hashing.
- `com.interviewiq.exception`: Centralizes error handling in `GlobalExceptionHandler` (`@RestControllerAdvice`) so every validation error, missing record, or unauthorized attempt returns a clean, predictable JSON error response.

---

## 3. How a Frontend Request Reaches the Backend

Let's trace what happens when you click **Submit Interview**:

1. `live-interview.js` calls `apiRequest('/api/interviews/12/submit', { method: 'POST' })`.
2. The browser sends the HTTP `POST` request along with the `JSESSIONID` session cookie.
3. Spring Security's `SecurityFilterChain` checks the session cookie, restores the logged-in `AuthenticatedUser`, and lets the request pass to `InterviewController`.
4. `InterviewController.submitInterview(12)` gets `SecurityUtils.getCurrentUserId()` and calls `interviewService.submitInterview(userId, 12)`.
5. `InterviewService` queries PostgreSQL ensuring the session belongs to `userId` (`findDetailedByIdAndUserId`), checks it is still `IN_PROGRESS`, runs `AnswerEvaluator` on each answer, saves `AnswerEvaluation` rows, updates `overallScore` and `status = COMPLETED`, and calls `roadmapService.syncRoadmapForUser(userId)`.
6. Spring converts the returned `InterviewResultResponse` DTO into JSON, and `results.js` renders your score breakdown.

---

## 4. How Data Is Stored and Retrieved

Flyway manages database creation cleanly in two versioned SQL scripts (`src/main/resources/db/migration/`):
- `V1__init_schema.sql` creates 7 tables with primary keys, foreign keys, `CHECK` constraints, and unique constraints:
  - `users` → `interview_sessions` (1-to-many)
  - `topics` → `questions` (1-to-many)
  - `interview_sessions` → `interview_answers` (1-to-many, pre-created in `question_order` 1..N when the interview starts so page refreshes never lose question order or saved text)
  - `interview_answers` → `answer_evaluations` (1-to-1)
  - `users` + `topics` → `roadmap_items` (unique per user and topic)
- `V2__seed_topics_and_questions.sql` populates 16 topics and 80 questions on first startup.

Hibernate is configured with `ddl-auto: validate`, meaning Hibernate verifies Java entities match Flyway's PostgreSQL tables instead of modifying tables behind your back.

---

## 5. How the Evaluation Algorithm Works

`RuleBasedAnswerEvaluator` is honest, deterministic, and does not pretend to be an LLM. It scores every answer out of `10.0` using four transparent components:

1. **Expected Concept Coverage (`0.0 – 5.0`):** Each question stores pipe-separated key concepts (for example `Encapsulation|Inheritance|Polymorphism|Abstraction`). The evaluator normalizes text, removes stop words, and checks phrase or core-token/stem matches to identify both **Strengths** and **Missing Concepts**.
2. **Relevant Domain Keywords (`0.0 – 2.0`):** Extracts unique technical terms from the question's expected concepts and suggested answer. Repeating the same keyword multiple times does not earn extra points, and pure comma-separated keyword lists without explanatory sentences are penalized.
3. **Completeness (`0.0 – 1.5`):** Compares meaningful word count against a difficulty-scaled target (`20` words for Beginner, `30` for Intermediate, `40` for Advanced).
4. **Clarity & Structure (`0.0 – 1.5`):** Rewards multi-sentence responses, explanatory connectors (`because`, `therefore`, `whereas`, `for example`), and healthy vocabulary diversity.

**Anti-Gaming Cap:** If an answer covers **zero** expected concepts, total score is capped (`2.0` or `3.5` max) even if the user writes a very long off-topic paragraph.

---

## 6. How Skill-Gap Analysis Is Calculated

In `AnswerEvaluationRepository`, a JPQL `GROUP BY` query computes real-time statistics directly in PostgreSQL across all completed sessions for the logged-in user:
- `AVG(e.score)`
- `COUNT(e.id)`
- `MAX(e.score)` and `MIN(e.score)`

`AnalyticsService` then classifies each topic:
- **Insufficient Attempts:** Fewer than `2` evaluated answers (prevents jumping to conclusions from a single lucky or unlucky question).
- **Strong Topic:** `>= 2` attempts and average score `>= 7.0`.
- **Weak Topic (Skill Gap):** `>= 2` attempts and average score `< 6.0`.
- **Developing:** `>= 2` attempts and average score between `6.0` and `6.9`.

---

## 7. How the Learning Roadmap Is Generated

Whenever you submit an interview (or click **Refresh from Analytics**), `RoadmapService.syncRoadmapForUser(userId)` reviews your aggregated topic scores:
- Any topic averaging below `6.5 / 10` automatically creates or updates a `roadmap_items` row.
- **Priority assignment:**
  - Average `< 4.5` → `HIGH`
  - Average `4.5 – 5.9` → `MEDIUM`
  - Average `6.0 – 6.4` → `LOW`
- Existing progress statuses (`TO_DO`, `IN_PROGRESS`, `COMPLETED`) are preserved when new evaluations come in, and you can update statuses anytime via `PATCH /api/roadmap/{itemId}/status`.

---

## 8. Key Java, Spring Boot & SQL Concepts Used (Interview Talking Points)

- **Constructor Dependency Injection:** Services and controllers receive dependencies via constructors (`private final ...`), making them immutable and easy to test with Mockito without booting Spring.
- **Layered Architecture & DTOs:** Keeping HTTP concerns in Controllers, business logic in Services, and SQL in Repositories keeps code modular and maintainable.
- **BCrypt Hashing:** Passwords are salted and hashed one-way (`BCryptPasswordEncoder`)—never stored or logged in plain text.
- **Authorization & Ownership Checks:** Every query for sessions, results, or roadmap items filters by `userId` from the authenticated security context (`findByIdAndUserId`), preventing Insecure Direct Object Reference (IDOR) vulnerabilities.
- **Strategy Design Pattern:** `AnswerEvaluator` decouples `InterviewService` from `RuleBasedAnswerEvaluator`, allowing seamless future integration with Gemini API.
- **SQL Aggregation & Constraints:** Using `GROUP BY`, `AVG()`, `UNIQUE` constraints, foreign keys, and Flyway migrations guarantees data integrity.
