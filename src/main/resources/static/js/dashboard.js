import { apiRequest, escapeHtml, formatDateTime, scoreBadgeClass } from "./api.js";
import { initProtectedLayout } from "./layout.js";

async function loadDashboard() {
    const user = await initProtectedLayout("Dashboard", "/dashboard.html");
    if (!user) return;

    const root = document.getElementById("dashboard-root");
    try {
        const data = await apiRequest("/api/dashboard");
        renderDashboard(root, data);
    } catch (err) {
        root.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

function renderDashboard(root, data) {
    const avgText = data.averageScore != null ? `${data.averageScore.toFixed(1)} / 10` : "No scores yet";
    const strongestText = data.strongestTopic ? escapeHtml(data.strongestTopic) : "Not enough data";
    const strongestMeta = data.strongestTopicScore != null ? `Avg ${data.strongestTopicScore.toFixed(1)} / 10` : "Complete an interview to measure";
    const weakestText = data.weakestTopic ? escapeHtml(data.weakestTopic) : "Not enough data";
    const weakestMeta = data.weakestTopicScore != null ? `Avg ${data.weakestTopicScore.toFixed(1)} / 10` : "Complete an interview to measure";

    root.innerHTML = `
        <section class="card mb-3" style="background: linear-gradient(120deg, #eef2ff 0%, #ffffff 70%);">
            <div class="flex-between">
                <div>
                    <span class="badge badge-primary">Target Role: ${escapeHtml(data.targetRoleLabel)}</span>
                    <h2 style="margin-top: 10px; font-size: 1.5rem;">Welcome back, ${escapeHtml(data.fullName)}</h2>
                    <p style="margin-top: 4px; color: var(--text-muted);">
                        Track your interview readiness, close skill gaps, and practice under realistic time limits.
                    </p>
                </div>
                <div class="flex-gap">
                    <a href="/interview-setup.html" class="btn btn-primary">Quick Start Interview</a>
                    <a href="/roadmap.html" class="btn btn-secondary">Roadmap (${data.pendingRoadmapTasks} pending)</a>
                </div>
            </div>
        </section>

        <section class="grid grid-4 mb-3">
            <div class="stat-card">
                <div class="stat-label">Completed Interviews</div>
                <div class="stat-value">${data.totalInterviewsCompleted}</div>
                <div class="stat-meta">Evaluated sessions</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Average Score</div>
                <div class="stat-value">${avgText}</div>
                <div class="stat-meta">Across completed interviews</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Readiness Indicator</div>
                <div class="stat-value" style="font-size: 1.3rem;">${escapeHtml(data.readinessIndicator)}</div>
                <div class="stat-meta">Calculated from performance history</div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Roadmap Tasks</div>
                <div class="stat-value">${data.pendingRoadmapTasks}</div>
                <div class="stat-meta">Pending study items</div>
            </div>
        </section>

        <section class="grid grid-2 mb-3">
            <div class="card">
                <div class="card-header">
                    <div>
                        <div class="card-title">Strongest Topic</div>
                        <div class="card-subtitle">Highest average evaluated score</div>
                    </div>
                    <span class="badge badge-success">Strength</span>
                </div>
                <div style="font-size: 1.25rem; font-weight: 700;">${strongestText}</div>
                <div class="stat-meta mt-1">${strongestMeta}</div>
            </div>

            <div class="card">
                <div class="card-header">
                    <div>
                        <div class="card-title">Weakest Topic</div>
                        <div class="card-subtitle">Recommended focus area</div>
                    </div>
                    <span class="badge badge-warning">Focus Area</span>
                </div>
                <div style="font-size: 1.25rem; font-weight: 700;">${weakestText}</div>
                <div class="stat-meta mt-1">${weakestMeta}</div>
            </div>
        </section>

        <section class="card">
            <div class="card-header">
                <div>
                    <div class="card-title">Recent Interview Activity</div>
                    <div class="card-subtitle">Your 5 most recent mock interview sessions</div>
                </div>
                <a href="/history.html" class="btn btn-secondary btn-sm">View All History</a>
            </div>
            ${renderRecentTable(data.recentInterviews)}
        </section>
    `;
}

function renderRecentTable(items) {
    if (!items || items.length === 0) {
        return `
            <div class="empty-state">
                <h3>No interviews yet</h3>
                <p>Start your first timed mock interview to see scores, topic breakdowns, and personalized recommendations.</p>
                <a href="/interview-setup.html" class="btn btn-primary mt-2">Start Your First Interview</a>
            </div>
        `;
    }

    return `
        <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Date</th>
                        <th>Role</th>
                        <th>Difficulty</th>
                        <th>Topics</th>
                        <th>Score</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    ${items.map(item => `
                        <tr>
                            <td>${formatDateTime(item.startedAt)}</td>
                            <td>${escapeHtml(item.roleLabel)}</td>
                            <td><span class="badge badge-neutral">${escapeHtml(item.difficultyLabel)}</span></td>
                            <td style="max-width:240px;">${escapeHtml(item.selectedTopics)}</td>
                            <td>
                                <span class="badge ${scoreBadgeClass(item.overallScore)}">
                                    ${item.overallScore != null ? `${item.overallScore.toFixed(1)} / 10` : "Pending"}
                                </span>
                            </td>
                            <td>
                                <span class="badge ${item.status === "COMPLETED" ? "badge-success" : "badge-info"}">
                                    ${item.status === "COMPLETED" ? "Completed" : "In Progress"}
                                </span>
                            </td>
                            <td>
                                ${item.status === "COMPLETED"
                                    ? `<a href="/results.html?sessionId=${item.sessionId}" class="btn btn-secondary btn-sm">View Results</a>`
                                    : `<a href="/live-interview.html?sessionId=${item.sessionId}" class="btn btn-primary btn-sm">Resume</a>`}
                            </td>
                        </tr>
                    `).join("")}
                </tbody>
            </table>
        </div>
    `;
}

loadDashboard();
