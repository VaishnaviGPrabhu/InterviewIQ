import { apiRequest, escapeHtml, formatDateTime, scoreBadgeClass } from "./api.js";
import { initProtectedLayout } from "./layout.js";

async function initHistory() {
    const user = await initProtectedLayout("Interview History", "/history.html");
    if (!user) return;

    const root = document.getElementById("history-root");
    root.innerHTML = `
        <section class="card mb-3">
            <div class="grid grid-4">
                <div class="form-group" style="margin-bottom:0;">
                    <label class="form-label" for="filter-role">Role</label>
                    <select id="filter-role" class="form-select">
                        <option value="">All Roles</option>
                        <option value="JAVA_DEVELOPER">Java Developer</option>
                        <option value="SOFTWARE_DEVELOPER">Software Developer</option>
                        <option value="DATA_SCIENTIST">Data Scientist</option>
                        <option value="AI_ML_ENGINEER">AI/ML Engineer</option>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label class="form-label" for="filter-difficulty">Difficulty</label>
                    <select id="filter-difficulty" class="form-select">
                        <option value="">All Difficulties</option>
                        <option value="BEGINNER">Beginner</option>
                        <option value="INTERMEDIATE">Intermediate</option>
                        <option value="ADVANCED">Advanced</option>
                        <option value="MIXED">Mixed</option>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0;">
                    <label class="form-label" for="filter-status">Status</label>
                    <select id="filter-status" class="form-select">
                        <option value="">All Statuses</option>
                        <option value="COMPLETED">Completed</option>
                        <option value="IN_PROGRESS">In Progress</option>
                    </select>
                </div>
                <div class="form-group" style="margin-bottom:0; display:flex; align-items:flex-end;">
                    <button id="apply-filters-btn" type="button" class="btn btn-primary btn-block">Apply Filters</button>
                </div>
            </div>
        </section>

        <section class="card" id="history-table-card">
            <div class="loading-box"><span class="spinner"></span><span>Loading sessions...</span></div>
        </section>
    `;

    document.getElementById("apply-filters-btn").addEventListener("click", loadHistoryTable);
    await loadHistoryTable();
}

async function loadHistoryTable() {
    const container = document.getElementById("history-table-card");
    const role = document.getElementById("filter-role").value;
    const difficulty = document.getElementById("filter-difficulty").value;
    const status = document.getElementById("filter-status").value;

    const params = new URLSearchParams();
    if (role) params.set("role", role);
    if (difficulty) params.set("difficulty", difficulty);
    if (status) params.set("status", status);

    container.innerHTML = `<div class="loading-box"><span class="spinner"></span><span>Loading sessions...</span></div>`;

    try {
        const sessions = await apiRequest(`/api/interviews/history?${params.toString()}`);
        if (sessions.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <h3>No interview sessions found</h3>
                    <p>Start a mock interview or adjust your filters to view past sessions.</p>
                    <a href="/interview-setup.html" class="btn btn-primary mt-2">Start Interview</a>
                </div>
            `;
            return;
        }

        container.innerHTML = `
            <div class="card-header">
                <div>
                    <h2 class="card-title">Past &amp; Active Sessions</h2>
                    <div class="card-subtitle">${sessions.length} session(s) found</div>
                </div>
            </div>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Started</th>
                            <th>Role</th>
                            <th>Difficulty</th>
                            <th>Topics</th>
                            <th>Questions</th>
                            <th>Score</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${sessions.map(s => `
                            <tr>
                                <td>${formatDateTime(s.startedAt)}</td>
                                <td>${escapeHtml(s.roleLabel)}</td>
                                <td><span class="badge badge-neutral">${escapeHtml(s.difficultyLabel)}</span></td>
                                <td style="max-width:260px;">${escapeHtml(s.selectedTopics)}</td>
                                <td>${s.totalQuestions}</td>
                                <td>
                                    <span class="badge ${scoreBadgeClass(s.overallScore)}">
                                        ${s.overallScore != null ? `${s.overallScore.toFixed(1)} / 10` : "Pending"}
                                    </span>
                                </td>
                                <td>
                                    <span class="badge ${s.status === "COMPLETED" ? "badge-success" : "badge-info"}">
                                        ${s.status === "COMPLETED" ? "Completed" : "In Progress"}
                                    </span>
                                </td>
                                <td>
                                    ${s.status === "COMPLETED"
                                        ? `<a href="/results.html?sessionId=${s.sessionId}" class="btn btn-secondary btn-sm">View Results</a>`
                                        : `<a href="/live-interview.html?sessionId=${s.sessionId}" class="btn btn-primary btn-sm">Resume</a>`}
                                </td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            </div>
        `;
    } catch (err) {
        container.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

initHistory();
