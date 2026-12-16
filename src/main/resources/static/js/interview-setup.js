import { apiRequest, escapeHtml, showToast } from "./api.js";
import { initProtectedLayout } from "./layout.js";

let allTopics = [];
let allRoles = [];

async function initSetup() {
    const user = await initProtectedLayout("Start Mock Interview", "/interview-setup.html");
    if (!user) return;

    const root = document.getElementById("setup-root");
    try {
        const [roles, topics] = await Promise.all([
            apiRequest("/api/question-bank/roles"),
            apiRequest("/api/question-bank/topics")
        ]);
        allRoles = roles;
        allTopics = topics;
        renderSetupPage(root, user);
    } catch (err) {
        root.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

function renderSetupPage(root, user) {
    const params = new URLSearchParams(window.location.search);
    const preselectedTopicId = params.get("topicId");

    root.innerHTML = `
        <section class="card mb-3">
            <div class="card-header">
                <div>
                    <h2 class="card-title">Configure Mock Interview Session</h2>
                    <p class="card-subtitle">Choose your role, difficulty, topics, and session length. Questions are randomly selected from PostgreSQL.</p>
                </div>
            </div>

            <div id="setup-error" class="alert alert-error hidden"></div>

            <form id="start-interview-form">
                <div class="grid grid-4">
                    <div class="form-group">
                        <label class="form-label" for="role">Target Role</label>
                        <select id="role" class="form-select">
                            ${allRoles.map(r => `
                                <option value="${r.code}" ${r.code === user.targetRole ? "selected" : ""}>${escapeHtml(r.displayName)}</option>
                            `).join("")}
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="difficulty">Difficulty</label>
                        <select id="difficulty" class="form-select">
                            <option value="BEGINNER" ${user.preferredDifficulty === "BEGINNER" ? "selected" : ""}>Beginner</option>
                            <option value="INTERMEDIATE" ${user.preferredDifficulty === "INTERMEDIATE" ? "selected" : ""}>Intermediate</option>
                            <option value="ADVANCED" ${user.preferredDifficulty === "ADVANCED" ? "selected" : ""}>Advanced</option>
                            <option value="MIXED">Mixed (All Levels)</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="questionCount">Number of Questions</label>
                        <select id="questionCount" class="form-select">
                            <option value="3">3 Questions (Quick Drill)</option>
                            <option value="5" selected>5 Questions (Standard)</option>
                            <option value="8">8 Questions (Extended)</option>
                            <option value="10">10 Questions (Full Round)</option>
                            <option value="15">15 Questions (Marathon)</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="durationMinutes">Timer (Minutes)</label>
                        <input id="durationMinutes" type="number" min="5" max="90" value="15" class="form-control">
                        <div class="form-hint">Recommended: 3 min per question</div>
                    </div>
                </div>

                <div class="form-group mt-2">
                    <div class="flex-between mb-2">
                        <label class="form-label" style="margin-bottom:0;">Select Topics</label>
                        <div class="flex-gap">
                            <button type="button" id="select-recommended-btn" class="btn btn-secondary btn-sm">Recommended for Role</button>
                            <button type="button" id="select-all-btn" class="btn btn-secondary btn-sm">Select All</button>
                            <button type="button" id="clear-topics-btn" class="btn btn-secondary btn-sm">Clear</button>
                        </div>
                    </div>
                    <div class="topic-grid" id="topic-checkboxes">
                        ${allTopics.map(t => {
                            const checked = preselectedTopicId ? String(t.id) === preselectedTopicId : false;
                            return `
                                <label class="topic-option">
                                    <input type="checkbox" name="topicIds" value="${t.id}" data-slug="${t.slug}" ${checked ? "checked" : ""}>
                                    <div>
                                        <div class="topic-name">${escapeHtml(t.name)}</div>
                                        <div class="topic-count">${t.questionCount} questions</div>
                                    </div>
                                </label>
                            `;
                        }).join("")}
                    </div>
                </div>

                <div class="flex-between mt-3">
                    <span style="font-size:0.86rem; color:var(--text-muted);" id="selected-summary">0 topics selected</span>
                    <button id="start-btn" type="submit" class="btn btn-primary">Start Timed Interview</button>
                </div>
            </form>
        </section>

        <section class="card">
            <div class="card-header">
                <div>
                    <h2 class="card-title">Question Bank Explorer</h2>
                    <p class="card-subtitle">Filter and review technical questions across roles, topics, and difficulty levels.</p>
                </div>
            </div>

            <div class="grid grid-4 mb-2">
                <div class="form-group" style="margin-bottom:0;">
                    <label class="form-label" for="qb-role">Filter Role</label>
                    <select id="qb-role" class="form-select">
                        <option value="">All Roles</option>
                        ${allRoles.map(r => `<option value="${r.code}">${escapeHtml(r.displayName)}</option>`).join("")}
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label class="form-label" for="qb-topic">Filter Topic</label>
                    <select id="qb-topic" class="form-select">
                        <option value="">All Topics</option>
                        ${allTopics.map(t => `<option value="${t.id}">${escapeHtml(t.name)}</option>`).join("")}
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label class="form-label" for="qb-difficulty">Filter Difficulty</label>
                    <select id="qb-difficulty" class="form-select">
                        <option value="">All Levels</option>
                        <option value="BEGINNER">Beginner</option>
                        <option value="INTERMEDIATE">Intermediate</option>
                        <option value="ADVANCED">Advanced</option>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0; display:flex; align-items:flex-end;">
                    <button type="button" id="qb-filter-btn" class="btn btn-secondary btn-block">Browse Questions</button>
                </div>
            </div>

            <div id="qb-results" class="mt-2">
                <p style="font-size:0.9rem; color:var(--text-muted);">Choose filters above and click "Browse Questions" to inspect the question bank.</p>
            </div>
        </section>
    `;

    const questionCountEl = document.getElementById("questionCount");
    const durationEl = document.getElementById("durationMinutes");
    questionCountEl.addEventListener("change", () => {
        durationEl.value = String(Math.max(5, Number(questionCountEl.value) * 3));
    });

    if (!preselectedTopicId) {
        applyRolePreset(user.targetRole);
    }
    updateTopicSummary();

    document.querySelectorAll('input[name="topicIds"]').forEach(cb => {
        cb.addEventListener("change", updateTopicSummary);
    });

    document.getElementById("select-recommended-btn").addEventListener("click", () => {
        applyRolePreset(document.getElementById("role").value);
        updateTopicSummary();
    });

    document.getElementById("select-all-btn").addEventListener("click", () => {
        document.querySelectorAll('input[name="topicIds"]').forEach(cb => { cb.checked = true; });
        updateTopicSummary();
    });

    document.getElementById("clear-topics-btn").addEventListener("click", () => {
        document.querySelectorAll('input[name="topicIds"]').forEach(cb => { cb.checked = false; });
        updateTopicSummary();
    });

    document.getElementById("start-interview-form").addEventListener("submit", handleStartInterview);
    document.getElementById("qb-filter-btn").addEventListener("click", loadQuestionBankPreview);
}

function applyRolePreset(role) {
    const presets = {
        JAVA_DEVELOPER: ["java-fundamentals", "oop", "collections", "exception-handling", "spring-boot", "sql", "rest-apis"],
        SOFTWARE_DEVELOPER: ["oop", "dsa", "sql", "dbms", "html", "css", "javascript", "rest-apis", "software-engineering"],
        DATA_SCIENTIST: ["python-data-analysis", "statistics-probability", "sql", "machine-learning-ai"],
        AI_ML_ENGINEER: ["machine-learning-ai", "python-data-analysis", "statistics-probability", "dsa"]
    };
    const slugs = new Set(presets[role] || []);
    document.querySelectorAll('input[name="topicIds"]').forEach(cb => {
        cb.checked = slugs.has(cb.dataset.slug);
    });
}

function updateTopicSummary() {
    const count = document.querySelectorAll('input[name="topicIds"]:checked').length;
    const summary = document.getElementById("selected-summary");
    if (summary) {
        summary.textContent = `${count} topic${count === 1 ? "" : "s"} selected`;
    }
}

async function handleStartInterview(e) {
    e.preventDefault();
    const errorBox = document.getElementById("setup-error");
    errorBox.classList.add("hidden");

    const topicIds = Array.from(document.querySelectorAll('input[name="topicIds"]:checked'))
        .map(cb => Number(cb.value));

    if (topicIds.length === 0) {
        errorBox.textContent = "Please select at least one topic before starting your interview.";
        errorBox.classList.remove("hidden");
        return;
    }

    const role = document.getElementById("role").value;
    const difficulty = document.getElementById("difficulty").value;
    const questionCount = Number(document.getElementById("questionCount").value);
    const durationMinutes = Number(document.getElementById("durationMinutes").value);

    const btn = document.getElementById("start-btn");
    btn.disabled = true;
    btn.textContent = "Preparing Interview...";

    try {
        const session = await apiRequest("/api/interviews/start", {
            method: "POST",
            body: JSON.stringify({ role, difficulty, topicIds, questionCount, durationMinutes })
        });
        showToast("Mock interview started!", "success");
        window.location.href = `/live-interview.html?sessionId=${session.id}`;
    } catch (err) {
        errorBox.textContent = err.message;
        errorBox.classList.remove("hidden");
        btn.disabled = false;
        btn.textContent = "Start Timed Interview";
    }
}

async function loadQuestionBankPreview() {
    const container = document.getElementById("qb-results");
    const role = document.getElementById("qb-role").value;
    const topicId = document.getElementById("qb-topic").value;
    const difficulty = document.getElementById("qb-difficulty").value;

    const params = new URLSearchParams();
    if (role) params.set("role", role);
    if (topicId) params.set("topicId", topicId);
    if (difficulty) params.set("difficulty", difficulty);

    container.innerHTML = `<div class="loading-box"><span class="spinner"></span><span>Loading questions...</span></div>`;

    try {
        const questions = await apiRequest(`/api/question-bank/questions?${params.toString()}`);
        if (questions.length === 0) {
            container.innerHTML = `<div class="empty-state"><h3>No matching questions</h3><p>Try clearing one of the filters.</p></div>`;
            return;
        }
        container.innerHTML = `
            <p class="mb-2" style="font-size:0.86rem; color:var(--text-muted);">Showing ${questions.length} question(s)</p>
            <div class="grid" style="gap:12px;">
                ${questions.map((q, idx) => `
                    <div class="card" style="padding:16px; background:var(--surface-subtle);">
                        <div class="flex-between mb-2">
                            <div class="flex-gap">
                                <span class="badge badge-primary">${escapeHtml(q.topicName)}</span>
                                <span class="badge badge-neutral">${escapeHtml(q.roleLabel)}</span>
                                <span class="badge badge-info">${escapeHtml(q.difficultyLabel)}</span>
                            </div>
                            <span style="font-size:0.8rem; color:var(--text-light);">#${idx + 1}</span>
                        </div>
                        <p style="font-weight:600;">${escapeHtml(q.questionText)}</p>
                        <details class="mt-2">
                            <summary style="cursor:pointer; font-size:0.86rem; font-weight:600; color:var(--primary);">Show Expected Concepts &amp; Suggested Answer</summary>
                            <div class="mt-1" style="font-size:0.88rem; color:var(--text-muted);">
                                <p><strong>Expected Concepts:</strong> ${q.expectedConcepts.map(c => escapeHtml(c)).join(" • ")}</p>
                                <p class="mt-1"><strong>Suggested Answer:</strong> ${escapeHtml(q.suggestedAnswer)}</p>
                            </div>
                        </details>
                    </div>
                `).join("")}
            </div>
        `;
    } catch (err) {
        container.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

initSetup();
