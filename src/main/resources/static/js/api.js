// Shared API client, UI helpers, and formatting utilities for InterviewIQ

export async function apiRequest(url, options = {}) {
    const { skipAuthRedirect = false, ...fetchOptions } = options;
    const config = {
        credentials: "same-origin",
        headers: {
            "Content-Type": "application/json",
            ...(fetchOptions.headers || {})
        },
        ...fetchOptions
    };

    const response = await fetch(url, config);
    const contentType = response.headers.get("content-type") || "";
    const data = contentType.includes("application/json")
        ? await response.json().catch(() => null)
        : null;

    if (!response.ok) {
        if (!skipAuthRedirect && response.status === 401
                && !window.location.pathname.endsWith("/login.html")
                && !window.location.pathname.endsWith("/register.html")) {
            window.location.href = "/login.html";
            throw new Error("Session expired. Redirecting to login.");
        }
        let message = data?.message || `Request failed (${response.status})`;
        if (data?.fieldErrors) {
            const firstErrors = Object.values(data.fieldErrors).join(" ");
            if (firstErrors) {
                message = firstErrors;
            }
        }
        const error = new Error(message);
        error.status = response.status;
        error.data = data;
        throw error;
    }

    return data;
}

export function showToast(message, type = "info") {
    let container = document.getElementById("toast-container");
    if (!container) {
        container = document.createElement("div");
        container.id = "toast-container";
        container.className = "toast-container";
        document.body.appendChild(container);
    }

    const toast = document.createElement("div");
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
        toast.remove();
    }, 3800);
}

export function escapeHtml(str) {
    if (str == null) return "";
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

export function formatDateTime(isoString) {
    if (!isoString) return "—";
    const date = new Date(isoString);
    if (Number.isNaN(date.getTime())) return "—";
    return date.toLocaleString(undefined, {
        year: "numeric",
        month: "short",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}

export function formatDurationSeconds(totalSeconds) {
    if (totalSeconds == null || totalSeconds < 0) return "0m 0s";
    const mins = Math.floor(totalSeconds / 60);
    const secs = Math.floor(totalSeconds % 60);
    return `${mins}m ${secs}s`;
}

export function scoreBadgeClass(score) {
    if (score == null) return "badge-neutral";
    if (score >= 7.5) return "badge-success";
    if (score >= 5.5) return "badge-warning";
    return "badge-danger";
}
