import { apiRequest, escapeHtml, formatDateTime, showToast } from "./api.js";
import { initProtectedLayout } from "./layout.js";

let roadmapItems = [];
let activeFilter = "ALL";

async function initRoadmap() {
    const user = await initProtectedLayout("Personalized Learning Roadmap", "/roadmap.html");
    if (!user) return;

    const root = document.getElementById("roadmap-root");
    try {
        roadmapItems = await apiRequest("/api/roadmap");
        renderRoadmapPage(root);
    } catch (err) {
        root.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

function renderRoadmapPage(root) {
    const filtered = activeFilter === "ALL"
        ? roadmapItems
        : roadmapItems.filter(i => i.status === activeFilter);

    const todoCount = roadmapItems.filter(i => i.status === "TO_DO").length;
    const inProgressCount = roadmapItems.filter(i => i.status === "IN_PROGRESS").length;
    const completedCount = roadmapItems.filter(i => i.status === "COMPLETED").length;

    root.innerHTML = `
        <section class="card mb-3">
            <div class="flex-between">
                <div>
                    <h2 class="card-title">Targeted Improvement Plan</h2>
                    <p class="card-subtitle">Automatically generated from topics where your average evaluation score is below 6.5 / 10.</p>
                </div>
                <button id="sync-roadmap-btn" type="button" class="btn btn-primary">Refresh from Analytics</button>
            </div>

            <div class="flex-gap mt-2">
                <button type="button" class="btn btn-sm ${activeFilter === "ALL" ? "btn-primary" : "btn-secondary"}" data-filter="ALL">All (${roadmapItems.length})</button>
                <button type="button" class="btn btn-sm ${activeFilter === "TO_DO" ? "btn-primary" : "btn-secondary"}" data-filter="TO_DO">To Do (${todoCount})</button>
                <button type="button" class="btn btn-sm ${activeFilter === "IN_PROGRESS" ? "btn-primary" : "btn-secondary"}" data-filter="IN_PROGRESS">In Progress (${inProgressCount})</button>
                <button type="button" class="btn btn-sm ${activeFilter === "COMPLETED" ? "btn-primary" : "btn-secondary"}" data-filter="COMPLETED">Completed (${completedCount})</button>
            </div>
        </section>

        <section id="roadmap-list" class="grid" style="gap:16px;">
            ${renderItems(filtered)}
        </section>
    `;

    root.querySelectorAll("[data-filter]").forEach(btn => {
        btn.addEventListener("click", () => {
            activeFilter = btn.dataset.filter;
            renderRoadmapPage(root);
        });
    });

    document.getElementById("sync-roadmap-btn").addEventListener("click", async () => {
        const btn = document.getElementById("sync-roadmap-btn");
        btn.disabled = true;
        btn.textContent = "Syncing...";
        try {
            roadmapItems = await apiRequest("/api/roadmap/sync", { method: "POST" });
            showToast("Roadmap updated from your latest evaluation scores.", "success");
            renderRoadmapPage(root);
        } catch (err) {
            showToast(err.message, "error");
            btn.disabled = false;
            btn.textContent = "Refresh from Analytics";
        }
    });

    root.querySelectorAll(".roadmap-status-select").forEach(select => {
        select.addEventListener("change", async (e) => {
            const itemId = Number(e.target.dataset.id);
            const status = e.target.value;
            try {
                const updated = await apiRequest(`/api/roadmap/${itemId}/status`, {
                    method: "PATCH",
                    body: JSON.stringify({ status })
                });
                roadmapItems = roadmapItems.map(item => item.id === itemId ? updated : item);
                showToast(`Updated "${updated.topicName}" status.`, "success");
                renderRoadmapPage(root);
            } catch (err) {
                showToast(err.message, "error");
            }
        });
    });
}

function renderItems(items) {
    if (!items || items.length === 0) {
        return `
            <div class="card empty-state">
                <h3>No roadmap tasks in this view</h3>
                <p>Complete mock interviews to generate personalized study recommendations for weak topics, or switch filter tabs.</p>
                <a href="/interview-setup.html" class="btn btn-primary mt-2">Start Mock Interview</a>
            </div>
        `;
    }

    return items.map(item => `
        <article class="card">
            <div class="flex-between mb-2">
                <div class="flex-gap">
                    <h3 style="font-size:1.1rem;">${escapeHtml(item.topicName)}</h3>
                    ${renderPriorityBadge(item.priority)}
                    ${item.averageScore != null ? `<span class="badge badge-neutral">Avg ${item.averageScore.toFixed(1)}/10</span>` : ""}
                </div>
                <div class="flex-gap">
                    <select class="form-select roadmap-status-select" data-id="${item.id}" style="width:auto; padding:6px 10px;">
                        <option value="TO_DO" ${item.status === "TO_DO" ? "selected" : ""}>To Do</option>
                        <option value="IN_PROGRESS" ${item.status === "IN_PROGRESS" ? "selected" : ""}>In Progress</option>
                        <option value="COMPLETED" ${item.status === "COMPLETED" ? "selected" : ""}>Completed</option>
                    </select>
                    <a href="/interview-setup.html?topicId=${item.topicId}" class="btn btn-secondary btn-sm">Practice Topic</a>
                </div>
            </div>

            <p style="font-size:0.9rem; color:var(--text-muted); margin-bottom:10px;">
                <strong>Why recommended:</strong> ${escapeHtml(item.reason)}
            </p>
            <p style="font-size:0.92rem; margin-bottom:8px;">
                <strong>Recommended Action:</strong> ${escapeHtml(item.recommendedAction)}
            </p>
            <p style="font-size:0.92rem; color:var(--primary);">
                <strong>Practice Objective:</strong> ${escapeHtml(item.practiceObjective)}
            </p>
            <div class="stat-meta mt-2">Last updated: ${formatDateTime(item.updatedAt)}</div>
        </article>
    `).join("");
}

function renderPriorityBadge(priority) {
    if (priority === "HIGH") return `<span class="badge badge-danger">High Priority</span>`;
    if (priority === "MEDIUM") return `<span class="badge badge-warning">Medium Priority</span>`;
    return `<span class="badge badge-info">Low Priority</span>`;
}

initRoadmap();
