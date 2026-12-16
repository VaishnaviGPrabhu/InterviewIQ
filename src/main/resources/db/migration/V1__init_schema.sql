-- InterviewIQ Initial PostgreSQL Schema

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    target_role VARCHAR(50) NOT NULL DEFAULT 'JAVA_DEVELOPER',
    preferred_difficulty VARCHAR(20) NOT NULL DEFAULT 'INTERMEDIATE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE topics (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE questions (
    id BIGSERIAL PRIMARY KEY,
    topic_id BIGINT NOT NULL REFERENCES topics(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    difficulty VARCHAR(20) NOT NULL CHECK (difficulty IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
    question_text TEXT NOT NULL,
    expected_concepts TEXT NOT NULL,
    suggested_answer TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_questions_topic ON questions(topic_id);
CREATE INDEX idx_questions_role_diff ON questions(role, difficulty);

CREATE TABLE interview_sessions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    difficulty VARCHAR(20) NOT NULL CHECK (difficulty IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'MIXED')),
    selected_topics TEXT NOT NULL,
    total_questions INT NOT NULL CHECK (total_questions > 0),
    duration_minutes INT NOT NULL CHECK (duration_minutes > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS' CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'EXPIRED')),
    overall_score DOUBLE PRECISION,
    overall_feedback TEXT,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP
);

CREATE INDEX idx_sessions_user_started ON interview_sessions(user_id, started_at DESC);

CREATE TABLE interview_answers (
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT NOT NULL REFERENCES interview_sessions(id) ON DELETE CASCADE,
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    question_order INT NOT NULL,
    user_answer TEXT NOT NULL DEFAULT '',
    saved_at TIMESTAMP,
    CONSTRAINT uq_session_question UNIQUE (session_id, question_id)
);

CREATE INDEX idx_answers_session_order ON interview_answers(session_id, question_order);

CREATE TABLE answer_evaluations (
    id BIGSERIAL PRIMARY KEY,
    answer_id BIGINT NOT NULL UNIQUE REFERENCES interview_answers(id) ON DELETE CASCADE,
    score DOUBLE PRECISION NOT NULL CHECK (score >= 0 AND score <= 10),
    concept_coverage_score DOUBLE PRECISION NOT NULL,
    keyword_relevance_score DOUBLE PRECISION NOT NULL,
    completeness_score DOUBLE PRECISION NOT NULL,
    quality_score DOUBLE PRECISION NOT NULL,
    strengths TEXT NOT NULL,
    missing_concepts TEXT NOT NULL,
    feedback_summary TEXT NOT NULL,
    suggested_answer TEXT NOT NULL,
    evaluator_type VARCHAR(30) NOT NULL DEFAULT 'RULE_BASED',
    evaluated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roadmap_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    topic_id BIGINT NOT NULL REFERENCES topics(id) ON DELETE CASCADE,
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('HIGH', 'MEDIUM', 'LOW')),
    average_score DOUBLE PRECISION,
    reason TEXT NOT NULL,
    recommended_action TEXT NOT NULL,
    practice_objective TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'TO_DO' CHECK (status IN ('TO_DO', 'IN_PROGRESS', 'COMPLETED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_topic_roadmap UNIQUE (user_id, topic_id)
);

CREATE INDEX idx_roadmap_user ON roadmap_items(user_id, priority);
