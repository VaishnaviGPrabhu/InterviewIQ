import { apiRequest, escapeHtml, formatDateTime, scoreBadgeClass } from "./api.js";
import { initProtectedLayout } from "./layout.js";

async function loadAnalytics() {
    const user = await initProtectedLayout("Skill-Gap Analytics", "/analytics.html");
    if (!user) return;

    const root = document.getElementById("analytics-root");
    try {
        const data = await apiRequest("/api/analytics/skills");
        renderAnalytics(root, data);
    } catch (err) {
        root.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

function renderAnalytics(root, data) {
    if (data.totalEvaluatedAnswers === 0) {
        root.innerHTML = `
            <div class="card empty-state">
                <h3>No analytics available yet</h3>
                <p>Complete at least one mock interview so InterviewIQ can aggregate your topic-wise strengths and skill gaps.</p>
                <a href="/interview-setup.html" class="btn btn-primary mt-2">Start Mock Interview</a>
            </div>
        `;
        return;
    }

    root.innerHTML = `
        <section class="grid grid-4 mb-3">
            <div class="stat-card">
                <div class="stat-label">Evaluated Answers</div>
                <div class="stat-value">${data.totalEvaluatedAnswers}</div>
                <div class="stat-meta">Across completed sessions</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Overall Topic Average</div>
                <div class="stat-value">${data.overallAverageScore != null ? `${data.overallAverageScore.toFixed(1)} / 10` : "—"}</div>
                <div class="stat-meta">Weighted across attempts</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Strong Topics</div>
                <div class="stat-value" style="color:var(--success);">${data.strongTopics.length}</div>
                <div class="stat-meta">Avg ≥ 7.0 (≥ 2 attempts)</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Weak Topics</div>
                <div class="stat-value" style="color:var(--danger);">${data.weakTopics.length}</div>
                <div class="stat-meta">Avg &lt; 6.0 (≥ 2 attempts)</div>
            </div>
        </section>

        <section class="grid grid-2 mb-3">
            <div class="card">
                <div class="card-header">
                    <div>
                        <div class="card-title">Topic Average Scores</div>
                        <div class="card-subtitle">Aggregated directly from PostgreSQL evaluations</div>
                    </div>
                </div>
                <div id="topic-chart-container" style="height:280px; position:relative;">
                    <canvas id="topic-bar-chart"></canvas>
                </div>
            </div>

            <div class="card">
                <div class="card-header">
                    <div>
                        <div class="card-title">Interview Score Trend</div>
                        <div class="card-subtitle">Progression across completed sessions</div>
                    </div>
                </div>
                <div id="trend-chart-container" style="height:280px; position:relative;">
                    <canvas id="score-trend-chart"></canvas>
                </div>
            </div>
        </section>

        <section class="grid grid-3 mb-3">
            <div class="card">
                <div class="card-header">
                    <div class="card-title" style="color:var(--success);">Strong Topics</div>
                    <span class="badge badge-success">${data.strongTopics.length}</span>
                </div>
                ${renderTopicList(data.strongTopics, "No strong topics identified yet (requires ≥ 2 attempts with avg ≥ 7.0).")}
            </div>

            <div class="card">
                <div class="card-header">
                    <div class="card-title" style="color:var(--danger);">Weak Topics (Skill Gaps)</div>
                    <span class="badge badge-danger">${data.weakTopics.length}</span>
                </div>
                ${renderTopicList(data.weakTopics, "No weak topics flagged right now.")}
            </div>

            <div class="card">
                <div class="card-header">
                    <div class="card-title" style="color:var(--info);">Insufficient Attempts</div>
                    <span class="badge badge-info">${data.insufficientAttemptTopics.length}</span>
                </div>
                ${renderTopicList(data.insufficientAttemptTopics, "All attempted topics have at least 2 evaluated answers.")}
            </div>
        </section>

        <section class="card">
            <div class="card-header">
                <div>
                    <div class="card-title">Detailed Topic Performance Breakdown</div>
                    <div class="card-subtitle">Minimum 2 attempts required before classifying as Strong or Weak</div>
                </div>
                <a href="/roadmap.html" class="btn btn-primary btn-sm">Open Learning Roadmap</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Topic</th>
                            <th>Attempts</th>
                            <th>Average Score</th>
                            <th>Best Score</th>
                            <th>Lowest Score</th>
                            <th>Classification</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${data.allTopics.map(t => `
                            <tr>
                                <td style="font-weight:600;">${escapeHtml(t.topicName)}</td>
                                <td>${t.attemptCount}</td>
                                <td><span class="badge ${scoreBadgeClass(t.averageScore)}">${t.averageScore.toFixed(1)} / 10</span></td>
                                <td>${t.bestScore.toFixed(1)}</td>
                                <td>${t.lowestScore.toFixed(1)}</td>
                                <td>${renderClassificationBadge(t.classification)}</td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            </div>
        </section>
    `;

    renderCharts(data);
}

function renderTopicList(list, emptyText) {
    if (!list || list.length === 0) {
        return `<p style="font-size:0.88rem; color:var(--text-muted);">${escapeHtml(emptyText)}</p>`;
    }
    return `
        <div class="grid" style="gap:10px;">
            ${list.map(t => `
                <div style="padding:10px 12px; background:var(--surface-subtle); border:1px solid var(--border); border-radius:8px;">
                    <div class="flex-between">
                        <strong style="font-size:0.92rem;">${escapeHtml(t.topicName)}</strong>
                        <span class="badge ${scoreBadgeClass(t.averageScore)}">${t.averageScore.toFixed(1)}/10</span>
                    </div>
                    <div class="stat-meta">${t.attemptCount} evaluated answer(s)</div>
                </div>
            `).join("")}
        </div>
    `;
}

function renderClassificationBadge(classification) {
    switch (classification) {
        case "STRONG":
            return `<span class="badge badge-success">Strong</span>`;
        case "WEAK":
            return `<span class="badge badge-danger">Weak</span>`;
        case "INSUFFICIENT_ATTEMPTS":
            return `<span class="badge badge-info">Insufficient Attempts</span>`;
        default:
            return `<span class="badge badge-warning">Developing</span>`;
    }
}

function renderCharts(data) {
    if (typeof window.Chart === "undefined") {
        // Fallback if offline / CDN blocked
        document.getElementById("topic-chart-container").innerHTML = `
            <div class="grid" style="gap:10px; overflow-y:auto; max-height:270px;">
                ${data.allTopics.map(t => `
                    <div>
                        <div class="flex-between" style="font-size:0.85rem;">
                            <span>${escapeHtml(t.topicName)}</span>
                            <strong>${t.averageScore.toFixed(1)}/10</strong>
                        </div>
                        <div class="progress-track mt-1">
                            <div class="progress-fill" style="width:${Math.min(100, t.averageScore * 10)}%;"></div>
                        </div>
                    </div>
                `).join("")}
            </div>
        `;
        document.getElementById("trend-chart-container").innerHTML = `
            <p style="font-size:0.9rem; color:var(--text-muted);">
                ${data.scoreTrends.map(p => `${formatDateTime(p.completedAt)}: ${p.score.toFixed(1)}/10`).join("<br>")}
            </p>
        `;
        return;
    }

    const topicCtx = document.getElementById("topic-bar-chart");
    new window.Chart(topicCtx, {
        type: "bar",
        data: {
            labels: data.allTopics.map(t => t.topicName),
            datasets: [{
                label: "Avg Score (/10)",
                data: data.allTopics.map(t => t.averageScore),
                backgroundColor: data.allTopics.map(t => t.averageScore >= 7 ? "#059669" : t.averageScore < 6 ? "#dc2626" : "#4f46e5"),
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: { beginAtZero: true, max: 10 }
            },
            plugins: { legend: { display: false } }
        }
    });

    const trendCtx = document.getElementById("score-trend-chart");
    new window.Chart(trendCtx, {
        type: "line",
        data: {
            labels: data.scoreTrends.map((p, idx) => `#${idx + 1} (${p.roleLabel})`),
            datasets: [{
                label: "Session Score (/10)",
                data: data.scoreTrends.map(p => p.score),
                borderColor: "#4f46e5",
                backgroundColor: "rgba(79, 70, 229, 0.12)",
                fill: true,
                tension: 0.25
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: { beginAtZero: true, max: 10 }
            }
        }
    });
}

loadAnalytics();
