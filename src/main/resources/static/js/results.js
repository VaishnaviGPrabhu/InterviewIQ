import { apiRequest, escapeHtml, formatDateTime, formatDurationSeconds, scoreBadgeClass } from "./api.js";
import { initProtectedLayout } from "./layout.js";

async function loadResults() {
    const user = await initProtectedLayout("Interview Results", "/history.html");
    if (!user) return;

    const root = document.getElementById("results-root");
    const params = new URLSearchParams(window.location.search);
    const sessionId = params.get("sessionId");

    if (!sessionId) {
        root.innerHTML = `
            <div class="card empty-state">
                <h3>No interview selected</h3>
                <p>Select a completed interview from your history to view detailed feedback.</p>
                <a href="/history.html" class="btn btn-primary mt-2">Go to Interview History</a>
            </div>
        `;
        return;
    }

    try {
        const result = await apiRequest(`/api/interviews/${sessionId}/results`);
        renderResults(root, result);
    } catch (err) {
        root.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

function renderResults(root, result) {
    root.innerHTML = `
        <section class="card mb-3">
            <div class="flex-between">
                <div>
                    <div class="flex-gap">
                        <span class="badge badge-primary">${escapeHtml(result.roleLabel)}</span>
                        <span class="badge badge-neutral">${escapeHtml(result.difficultyLabel)}</span>
                        <span class="badge badge-success">Completed</span>
                    </div>
                    <h2 class="mt-2" style="font-size:1.55rem;">Overall Score: ${result.overallScore.toFixed(1)} / 10</h2>
                    <p class="mt-1" style="color:var(--text-muted);">${escapeHtml(result.overallFeedback)}</p>
                </div>
                <div class="flex-gap">
                    <a href="/roadmap.html" class="btn btn-primary">View Updated Roadmap</a>
                    <a href="/analytics.html" class="btn btn-secondary">Skill Analytics</a>
                    <a href="/interview-setup.html" class="btn btn-secondary">New Interview</a>
                </div>
            </div>

            <div class="grid grid-4 mt-3" style="padding-top:16px; border-top:1px solid var(--border);">
                <div>
                    <div class="stat-label">Completed On</div>
                    <div style="font-weight:600; margin-top:4px;">${formatDateTime(result.completedAt)}</div>
                </div>
                <div>
                    <div class="stat-label">Time Used</div>
                    <div style="font-weight:600; margin-top:4px;">${formatDurationSeconds(result.actualDurationSeconds)} / ${result.durationMinutes}m</div>
                </div>
                <div>
                    <div class="stat-label">Questions</div>
                    <div style="font-weight:600; margin-top:4px;">${result.totalQuestions}</div>
                </div>
                <div>
                    <div class="stat-label">Topics Covered</div>
                    <div style="font-weight:600; margin-top:4px;">${escapeHtml(result.selectedTopics)}</div>
                </div>
            </div>
        </section>

        <section class="grid" style="gap:18px;">
            ${result.questions.map(q => renderQuestionCard(q)).join("")}
        </section>
    `;
}

function renderQuestionCard(q) {
    const answerDisplay = q.userAnswer && q.userAnswer.trim()
        ? escapeHtml(q.userAnswer)
        : `<em style="color:var(--text-light);">No answer submitted.</em>`;

    return `
        <article class="card">
            <div class="flex-between mb-2">
                <div class="flex-gap">
                    <span class="badge badge-neutral">Question ${q.questionOrder}</span>
                    <span class="badge badge-info">${escapeHtml(q.topicName)}</span>
                    <span class="badge badge-neutral">${escapeHtml(q.difficultyLabel)}</span>
                </div>
                <span class="badge ${scoreBadgeClass(q.score)}" style="font-size:0.88rem; padding:5px 12px;">
                    Score: ${q.score.toFixed(1)} / 10
                </span>
            </div>

            <h3 style="font-size:1.08rem; margin-bottom:14px;">${escapeHtml(q.questionText)}</h3>

            <div class="grid grid-4 mb-2" style="background:var(--surface-subtle); padding:12px; border-radius:8px; border:1px solid var(--border);">
                <div>
                    <div class="stat-label">Concept Coverage</div>
                    <div style="font-weight:700;">${q.conceptCoverageScore.toFixed(1)} / 5.0</div>
                </div>
                <div>
                    <div class="stat-label">Keyword Relevance</div>
                    <div style="font-weight:700;">${q.keywordRelevanceScore.toFixed(1)} / 2.0</div>
                </div>
                <div>
                    <div class="stat-label">Completeness</div>
                    <div style="font-weight:700;">${q.completenessScore.toFixed(1)} / 1.5</div>
                </div>
                <div>
                    <div class="stat-label">Clarity &amp; Structure</div>
                    <div style="font-weight:700;">${q.qualityScore.toFixed(1)} / 1.5</div>
                </div>
            </div>

            <div class="mb-2">
                <div class="form-label">Your Submitted Answer</div>
                <div style="padding:12px; background:var(--surface-subtle); border:1px solid var(--border); border-radius:8px; white-space:pre-wrap; font-size:0.92rem;">${answerDisplay}</div>
            </div>

            <div class="alert alert-info mb-2">
                <strong>Evaluation Feedback (${escapeHtml(q.evaluatorType)}):</strong> ${escapeHtml(q.feedbackSummary)}
            </div>

            <div class="grid grid-2">
                <div>
                    <div class="form-label" style="color:var(--success);">Strengths</div>
                    ${q.strengths.length > 0
                        ? `<ul style="padding-left:18px; font-size:0.9rem; color:var(--text-muted);">${q.strengths.map(s => `<li>${escapeHtml(s)}</li>`).join("")}</ul>`
                        : `<p style="font-size:0.88rem; color:var(--text-light);">None noted.</p>`}
                </div>
                <div>
                    <div class="form-label" style="color:var(--warning);">Missing Concepts</div>
                    ${q.missingConcepts.length > 0
                        ? `<div class="flex-gap">${q.missingConcepts.map(m => `<span class="badge badge-warning">${escapeHtml(m)}</span>`).join("")}</div>`
                        : `<p style="font-size:0.88rem; color:var(--success);">All expected concepts were covered!</p>`}
                </div>
            </div>

            <details class="mt-2" open>
                <summary style="cursor:pointer; font-weight:600; color:var(--primary); font-size:0.92rem;">Suggested Model Answer</summary>
                <div class="mt-1" style="padding:12px; background:#f8fafc; border-left:3px solid var(--primary); border-radius:6px; font-size:0.91rem;">
                    ${escapeHtml(q.suggestedAnswer)}
                </div>
            </details>
        </article>
    `;
}

loadResults();
