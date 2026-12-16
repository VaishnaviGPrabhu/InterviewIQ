import { apiRequest, escapeHtml, formatDateTime, showToast } from "./api.js";
import { initProtectedLayout } from "./layout.js";

async function initProfile() {
    const user = await initProtectedLayout("Profile & Settings", "/profile.html");
    if (!user) return;

    const root = document.getElementById("profile-root");
    try {
        const profile = await apiRequest("/api/profile");
        renderProfile(root, profile);
    } catch (err) {
        root.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

function renderProfile(root, profile) {
    root.innerHTML = `
        <div class="grid grid-2">
            <section class="card">
                <div class="card-header">
                    <div>
                        <h2 class="card-title">Account Preferences</h2>
                        <p class="card-subtitle">Update your name, target role, and default interview difficulty.</p>
                    </div>
                </div>

                <div id="profile-alert" class="alert hidden"></div>

                <form id="profile-form">
                    <div class="form-group">
                        <label class="form-label" for="email">Email Address</label>
                        <input id="email" type="email" class="form-control" value="${escapeHtml(profile.email)}" disabled>
                        <div class="form-hint">Account created on ${formatDateTime(profile.createdAt)}</div>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="fullName">Full Name</label>
                        <input id="fullName" type="text" class="form-control" value="${escapeHtml(profile.fullName)}" required minlength="2">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="targetRole">Target Role</label>
                        <select id="targetRole" class="form-select">
                            <option value="JAVA_DEVELOPER" ${profile.targetRole === "JAVA_DEVELOPER" ? "selected" : ""}>Java Developer</option>
                            <option value="SOFTWARE_DEVELOPER" ${profile.targetRole === "SOFTWARE_DEVELOPER" ? "selected" : ""}>Software Developer</option>
                            <option value="DATA_SCIENTIST" ${profile.targetRole === "DATA_SCIENTIST" ? "selected" : ""}>Data Scientist</option>
                            <option value="AI_ML_ENGINEER" ${profile.targetRole === "AI_ML_ENGINEER" ? "selected" : ""}>AI/ML Engineer</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="preferredDifficulty">Preferred Difficulty</label>
                        <select id="preferredDifficulty" class="form-select">
                            <option value="BEGINNER" ${profile.preferredDifficulty === "BEGINNER" ? "selected" : ""}>Beginner</option>
                            <option value="INTERMEDIATE" ${profile.preferredDifficulty === "INTERMEDIATE" ? "selected" : ""}>Intermediate</option>
                            <option value="ADVANCED" ${profile.preferredDifficulty === "ADVANCED" ? "selected" : ""}>Advanced</option>
                        </select>
                    </div>

                    <button id="save-profile-btn" type="submit" class="btn btn-primary">Save Preferences</button>
                </form>
            </section>

            <section class="card">
                <div class="card-header">
                    <div>
                        <h2 class="card-title">Security &amp; Password</h2>
                        <p class="card-subtitle">Change your password. Passwords are stored securely with BCrypt hashing.</p>
                    </div>
                </div>

                <div id="password-alert" class="alert hidden"></div>

                <form id="password-form">
                    <div class="form-group">
                        <label class="form-label" for="currentPassword">Current Password</label>
                        <input id="currentPassword" type="password" class="form-control" required>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="newPassword">New Password</label>
                        <input id="newPassword" type="password" class="form-control" minlength="6" required>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="confirmPassword">Confirm New Password</label>
                        <input id="confirmPassword" type="password" class="form-control" minlength="6" required>
                    </div>

                    <button id="change-password-btn" type="submit" class="btn btn-secondary">Update Password</button>
                </form>
            </section>
        </div>
    `;

    document.getElementById("profile-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        const alertEl = document.getElementById("profile-alert");
        alertEl.className = "alert hidden";

        const btn = document.getElementById("save-profile-btn");
        btn.disabled = true;
        btn.textContent = "Saving...";

        try {
            const updated = await apiRequest("/api/profile", {
                method: "PUT",
                body: JSON.stringify({
                    fullName: document.getElementById("fullName").value.trim(),
                    targetRole: document.getElementById("targetRole").value,
                    preferredDifficulty: document.getElementById("preferredDifficulty").value
                })
            });
            const pillName = document.querySelector(".user-pill-name");
            const pillRole = document.querySelector(".user-pill-role");
            if (pillName) pillName.textContent = updated.fullName;
            if (pillRole) pillRole.textContent = updated.targetRoleLabel;
            alertEl.textContent = "Profile preferences updated.";
            alertEl.className = "alert alert-success";
            showToast("Profile updated.", "success");
        } catch (err) {
            alertEl.textContent = err.message;
            alertEl.className = "alert alert-error";
        } finally {
            btn.disabled = false;
            btn.textContent = "Save Preferences";
        }
    });

    document.getElementById("password-form").addEventListener("submit", async (e) => {
        e.preventDefault();
        const alertEl = document.getElementById("password-alert");
        alertEl.className = "alert hidden";

        const currentPassword = document.getElementById("currentPassword").value;
        const newPassword = document.getElementById("newPassword").value;
        const confirmPassword = document.getElementById("confirmPassword").value;

        if (newPassword !== confirmPassword) {
            alertEl.textContent = "New password and confirmation do not match.";
            alertEl.className = "alert alert-error";
            return;
        }

        const btn = document.getElementById("change-password-btn");
        btn.disabled = true;
        btn.textContent = "Updating...";

        try {
            await apiRequest("/api/profile/password", {
                method: "PUT",
                body: JSON.stringify({ currentPassword, newPassword })
            });
            document.getElementById("password-form").reset();
            alertEl.textContent = "Password changed successfully.";
            alertEl.className = "alert alert-success";
            showToast("Password changed.", "success");
        } catch (err) {
            alertEl.textContent = err.message;
            alertEl.className = "alert alert-error";
        } finally {
            btn.disabled = false;
            btn.textContent = "Update Password";
        }
    });
}

initProfile();
