import { apiRequest, showToast } from "./api.js";

const alertBox = document.getElementById("auth-alert");

function showError(message) {
    if (!alertBox) return;
    alertBox.textContent = message;
    alertBox.classList.remove("hidden");
}

function clearError() {
    if (!alertBox) return;
    alertBox.classList.add("hidden");
    alertBox.textContent = "";
}

async function redirectIfAuthenticated() {
    try {
        await apiRequest("/api/auth/me", { skipAuthRedirect: true });
        window.location.href = "/dashboard.html";
    } catch {
        // Not signed in; stay on auth page
    }
}

redirectIfAuthenticated();

const loginForm = document.getElementById("login-form");
if (loginForm) {
    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        clearError();
        const btn = document.getElementById("login-btn");
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        if (!email || !password) {
            showError("Please enter both your email and password.");
            return;
        }

        btn.disabled = true;
        btn.textContent = "Signing in...";

        try {
            await apiRequest("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({ email, password })
            });
            showToast("Signed in successfully.", "success");
            window.location.href = "/dashboard.html";
        } catch (err) {
            showError(err.message);
            btn.disabled = false;
            btn.textContent = "Sign In";
        }
    });
}

const registerForm = document.getElementById("register-form");
if (registerForm) {
    registerForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        clearError();
        const btn = document.getElementById("register-btn");
        const fullName = document.getElementById("fullName").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const targetRole = document.getElementById("targetRole").value;
        const preferredDifficulty = document.getElementById("preferredDifficulty").value;

        if (fullName.length < 2) {
            showError("Full name must be at least 2 characters.");
            return;
        }
        if (password.length < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }

        btn.disabled = true;
        btn.textContent = "Creating account...";

        try {
            await apiRequest("/api/auth/register", {
                method: "POST",
                body: JSON.stringify({ fullName, email, password, targetRole, preferredDifficulty })
            });
            // Automatically sign in the newly registered user
            await apiRequest("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({ email, password })
            });
            showToast("Account created! Welcome to InterviewIQ.", "success");
            window.location.href = "/dashboard.html";
        } catch (err) {
            showError(err.message);
            btn.disabled = false;
            btn.textContent = "Create Account";
        }
    });
}
