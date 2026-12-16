import { apiRequest, escapeHtml, showToast } from "./api.js";

const NAV_ITEMS = [
    { href: "/dashboard.html", label: "Dashboard", icon: "📊" },
    { href: "/interview-setup.html", label: "Start Interview", icon: "🎯" },
    { href: "/history.html", label: "Interview History", icon: "🗂️" },
    { href: "/analytics.html", label: "Skill Analytics", icon: "📈" },
    { href: "/roadmap.html", label: "Learning Roadmap", icon: "🧭" },
    { href: "/profile.html", label: "Profile & Settings", icon: "⚙️" }
];

export async function initProtectedLayout(pageTitle, activeHref) {
    const appRoot = document.getElementById("app-shell");
    if (!appRoot) return null;

    let user;
    try {
        user = await apiRequest("/api/auth/me");
    } catch {
        window.location.href = "/login.html";
        return null;
    }

    const sidebarHtml = `
        <aside class="sidebar" id="sidebar">
            <div class="sidebar-brand">
                <a href="/dashboard.html" class="brand-mark" style="text-decoration:none;">
                    <span class="brand-icon">IQ</span>
                    <span>InterviewIQ</span>
                </a>
                <button class="btn btn-ghost btn-sm mobile-menu-btn" id="close-sidebar-btn" type="button" aria-label="Close navigation">✕</button>
            </div>
            <nav class="sidebar-nav" aria-label="Main navigation">
                ${NAV_ITEMS.map(item => `
                    <a href="${item.href}" class="nav-link ${item.href === activeHref ? "active" : ""}">
                        <span>${item.icon}</span>
                        <span>${item.label}</span>
                    </a>
                `).join("")}
            </nav>
            <div class="sidebar-footer">
                <div class="user-pill">
                    <div class="user-pill-name">${escapeHtml(user.fullName)}</div>
                    <div class="user-pill-role">${escapeHtml(user.targetRoleLabel)}</div>
                </div>
                <button id="logout-btn" class="btn btn-ghost btn-sm btn-block" type="button">Log Out</button>
            </div>
        </aside>
    `;

    const existingMain = appRoot.innerHTML;
    appRoot.innerHTML = `
        ${sidebarHtml}
        <div class="main-area">
            <header class="topbar">
                <div class="topbar-left">
                    <button class="mobile-menu-btn" id="open-sidebar-btn" type="button" aria-label="Open navigation">☰</button>
                    <h1 class="topbar-title">${escapeHtml(pageTitle)}</h1>
                </div>
                <div class="flex-gap">
                    <a href="/interview-setup.html" class="btn btn-primary btn-sm">+ New Interview</a>
                </div>
            </header>
            <main class="page-content" id="page-content">
                ${existingMain}
            </main>
        </div>
    `;

    const sidebar = document.getElementById("sidebar");
    document.getElementById("open-sidebar-btn")?.addEventListener("click", () => sidebar.classList.add("open"));
    document.getElementById("close-sidebar-btn")?.addEventListener("click", () => sidebar.classList.remove("open"));

    document.getElementById("logout-btn")?.addEventListener("click", async () => {
        if (!window.confirm("Are you sure you want to log out?")) {
            return;
        }
        try {
            await apiRequest("/api/auth/logout", { method: "POST" });
            showToast("Logged out successfully.", "success");
            window.location.href = "/login.html";
        } catch (err) {
            showToast(err.message, "error");
        }
    });

    return user;
}
