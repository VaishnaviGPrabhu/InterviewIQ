import { apiRequest, escapeHtml, showToast } from "./api.js";
import { initProtectedLayout } from "./layout.js";

let sessionData = null;
let currentIndex = 0;
let remainingSeconds = 0;
let timerInterval = null;
let autoSaveTimeout = null;
let isSubmitting = false;
let dirty = false;

async function initLiveInterview() {
    const user = await initProtectedLayout("Live Mock Interview", "/interview-setup.html");
    if (!user) return;

    const root = document.getElementById("live-root");
    const params = new URLSearchParams(window.location.search);
    const sessionId = params.get("sessionId");

    if (!sessionId) {
        root.innerHTML = `
            <div class="card empty-state">
                <h3>No interview session specified</h3>
                <p>Start a new mock interview or resume one from your history.</p>
                <a href="/interview-setup.html" class="btn btn-primary mt-2">Go to Interview Setup</a>
            </div>
        `;
        return;
    }

    try {
        sessionData = await apiRequest(`/api/interviews/${sessionId}`);
        if (sessionData.status === "COMPLETED") {
            window.location.href = `/results.html?sessionId=${sessionData.id}`;
            return;
        }

        const savedIdx = Number(sessionStorage.getItem(`interviewiq_qidx_${sessionData.id}`) || "0");
        if (savedIdx >= 0 && savedIdx < sessionData.questions.length) {
            currentIndex = savedIdx;
        }

        remainingSeconds = sessionData.remainingSeconds;
        renderInterviewRoom(root);
        startTimer();

        if (remainingSeconds <= 0) {
            await handleSubmit(true);
        }
    } catch (err) {
        root.innerHTML = `<div class="alert alert-error">${escapeHtml(err.message)}</div>`;
    }
}

function renderInterviewRoom(root) {
    root.innerHTML = `
        <section class="card mb-3">
            <div class="flex-between">
                <div>
                    <div class="flex-gap">
                        <span class="badge badge-primary">${escapeHtml(sessionData.roleLabel)}</span>
                        <span class="badge badge-neutral">${escapeHtml(sessionData.difficultyLabel)}</span>
                    </div>
                    <h2 class="mt-1" style="font-size:1.15rem;" id="question-progress-title"></h2>
                </div>
                <div class="flex-gap">
                    <div id="timer-box" class="timer-box" aria-live="polite">
                        <span>⏱</span>
                        <span id="timer-text">--:--</span>
                    </div>
                    <button id="open-submit-modal-btn" type="button" class="btn btn-primary">Submit Interview</button>
                </div>
            </div>

            <div class="progress-track mt-2">
                <div id="session-progress-bar" class="progress-fill" style="width:0%;"></div>
            </div>

            <div class="question-nav-pills mt-2" id="question-pills"></div>
        </section>

        <section class="card">
            <div class="flex-between mb-2">
                <div class="flex-gap">
                    <span id="q-topic-badge" class="badge badge-info"></span>
                    <span id="q-diff-badge" class="badge badge-neutral"></span>
                </div>
                <span id="save-status" style="font-size:0.83rem; color:var(--text-light);">Ready</span>
            </div>

            <h3 id="question-text" style="font-size:1.2rem; line-height:1.5; margin-bottom:16px;"></h3>

            <div class="form-group">
                <label class="form-label" for="answer-textarea">Your Answer</label>
                <textarea id="answer-textarea" class="form-textarea" placeholder="Explain your reasoning clearly, mention core concepts, trade-offs, and concrete examples..."></textarea>
                <div class="flex-between mt-1">
                    <span class="form-hint">Answers auto-save automatically while you type and when switching questions.</span>
                    <span id="word-count" class="form-hint">0 words</span>
                </div>
            </div>

            <div class="flex-between mt-2">
                <div class="flex-gap">
                    <button id="prev-btn" type="button" class="btn btn-secondary">← Previous</button>
                    <button id="next-btn" type="button" class="btn btn-secondary">Next →</button>
                </div>
                <button id="save-btn" type="button" class="btn btn-secondary">Save Answer</button>
            </div>
        </section>
    `;

    const textarea = document.getElementById("answer-textarea");
    textarea.addEventListener("input", () => {
        const currentQ = sessionData.questions[currentIndex];
        currentQ.userAnswer = textarea.value;
        currentQ.answered = textarea.value.trim().length > 0;
        dirty = true;
        updateWordCount(textarea.value);
        renderPills();
        setSaveStatus("Unsaved changes...");
        clearTimeout(autoSaveTimeout);
        autoSaveTimeout = setTimeout(() => {
            saveCurrentAnswer(true);
        }, 600);
    });

    window.addEventListener("beforeunload", (event) => {
        if (dirty && !isSubmitting) {
            event.preventDefault();
            event.returnValue = "";
        }
    });

    document.getElementById("prev-btn").addEventListener("click", () => navigateTo(currentIndex - 1));
    document.getElementById("next-btn").addEventListener("click", () => navigateTo(currentIndex + 1));
    document.getElementById("save-btn").addEventListener("click", () => saveCurrentAnswer(false));
    document.getElementById("open-submit-modal-btn").addEventListener("click", openSubmitModal);
    document.getElementById("cancel-submit-btn").addEventListener("click", closeSubmitModal);
    document.getElementById("confirm-submit-btn").addEventListener("click", () => handleSubmit(false));

    renderCurrentQuestion();
}

function renderCurrentQuestion() {
    const q = sessionData.questions[currentIndex];
    const total = sessionData.questions.length;

    document.getElementById("question-progress-title").textContent = `Question ${currentIndex + 1} of ${total}`;
    document.getElementById("q-topic-badge").textContent = q.topicName;
    document.getElementById("q-diff-badge").textContent = q.difficultyLabel;
    document.getElementById("question-text").textContent = q.questionText;

    const textarea = document.getElementById("answer-textarea");
    textarea.value = q.userAnswer || "";
    updateWordCount(textarea.value);

    updateProgressBar();

    document.getElementById("prev-btn").disabled = currentIndex === 0;
    document.getElementById("next-btn").disabled = currentIndex === total - 1;

    sessionStorage.setItem(`interviewiq_qidx_${sessionData.id}`, String(currentIndex));
    renderPills();
}

function updateProgressBar() {
    const total = sessionData.questions.length;
    const answeredCount = sessionData.questions.filter(item => item.answered).length;
    const bar = document.getElementById("session-progress-bar");
    if (bar) {
        bar.style.width = `${Math.round((answeredCount / total) * 100)}%`;
    }
}

function renderPills() {
    const pillsEl = document.getElementById("question-pills");
    pillsEl.innerHTML = sessionData.questions.map((q, idx) => {
        const classes = ["q-pill"];
        if (q.answered) classes.push("answered");
        if (idx === currentIndex) classes.push("active");
        return `<button type="button" class="${classes.join(" ")}" data-idx="${idx}" title="Question ${idx + 1}">${idx + 1}</button>`;
    }).join("");

    pillsEl.querySelectorAll(".q-pill").forEach(btn => {
        btn.addEventListener("click", () => navigateTo(Number(btn.dataset.idx)));
    });
}

async function navigateTo(targetIndex) {
    if (targetIndex < 0 || targetIndex >= sessionData.questions.length || targetIndex === currentIndex) {
        return;
    }
    if (dirty) {
        await saveCurrentAnswer(true);
    }
    currentIndex = targetIndex;
    renderCurrentQuestion();
}

async function saveCurrentAnswer(silent = false) {
    if (!sessionData || isSubmitting) return;
    clearTimeout(autoSaveTimeout);
    const q = sessionData.questions[currentIndex];
    const answerText = document.getElementById("answer-textarea").value;
    q.userAnswer = answerText;
    q.answered = answerText.trim().length > 0;

    setSaveStatus("Saving...");
    try {
        const res = await apiRequest(`/api/interviews/${sessionData.id}/answers/${q.questionId}`, {
            method: "PUT",
            body: JSON.stringify({ answerText })
        });
        const latestTextareaValue = document.getElementById("answer-textarea")?.value ?? "";
        dirty = latestTextareaValue !== answerText;
        const timeStr = new Date(res.savedAt).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit", second: "2-digit" });
        setSaveStatus(dirty ? "Unsaved changes..." : `Saved at ${timeStr}`);
        updateProgressBar();
        renderPills();
        if (!silent) {
            showToast("Answer saved.", "success");
        }
    } catch (err) {
        setSaveStatus("Save failed");
        if (!silent) {
            showToast(err.message, "error");
        }
    }
}

function startTimer() {
    updateTimerDisplay();
    timerInterval = setInterval(async () => {
        remainingSeconds = Math.max(0, remainingSeconds - 1);
        updateTimerDisplay();
        if (remainingSeconds <= 0) {
            clearInterval(timerInterval);
            await handleSubmit(true);
        }
    }, 1000);
}

function updateTimerDisplay() {
    const mins = Math.floor(remainingSeconds / 60);
    const secs = remainingSeconds % 60;
    const formatted = `${String(mins).padStart(2, "0")}:${String(secs).padStart(2, "0")}`;
    const timerText = document.getElementById("timer-text");
    const timerBox = document.getElementById("timer-box");
    if (!timerText || !timerBox) return;

    timerText.textContent = formatted;
    timerBox.classList.remove("warning", "urgent");
    if (remainingSeconds <= 30) {
        timerBox.classList.add("urgent");
    } else if (remainingSeconds <= 120) {
        timerBox.classList.add("warning");
    }
}

function openSubmitModal() {
    const answeredCount = sessionData.questions.filter(q => q.userAnswer && q.userAnswer.trim().length > 0).length;
    const total = sessionData.questions.length;
    const unanswered = total - answeredCount;
    const summaryEl = document.getElementById("submit-modal-summary");

    summaryEl.textContent = unanswered > 0
        ? `You have answered ${answeredCount} of ${total} questions (${unanswered} unanswered). Unanswered questions will receive a score of 0. Are you sure you want to submit now?`
        : `You have answered all ${total} questions. Ready to evaluate your responses and view your results?`;

    document.getElementById("submit-modal").classList.add("open");
}

function closeSubmitModal() {
    document.getElementById("submit-modal").classList.remove("open");
}

async function handleSubmit(dueToTimeout = false) {
    if (isSubmitting) return;
    isSubmitting = true;
    clearInterval(timerInterval);
    clearTimeout(autoSaveTimeout);

    const confirmBtn = document.getElementById("confirm-submit-btn");
    const openBtn = document.getElementById("open-submit-modal-btn");
    if (confirmBtn) {
        confirmBtn.disabled = true;
        confirmBtn.textContent = "Evaluating...";
    }
    if (openBtn) {
        openBtn.disabled = true;
        openBtn.textContent = "Evaluating...";
    }

    try {
        if (dirty) {
            const q = sessionData.questions[currentIndex];
            const answerText = document.getElementById("answer-textarea").value;
            await apiRequest(`/api/interviews/${sessionData.id}/answers/${q.questionId}`, {
                method: "PUT",
                body: JSON.stringify({ answerText })
            }).catch(() => {});
        }

        await apiRequest(`/api/interviews/${sessionData.id}/submit`, { method: "POST" });
        sessionStorage.removeItem(`interviewiq_qidx_${sessionData.id}`);
        showToast(
            dueToTimeout ? "Time expired! Your interview was automatically submitted." : "Interview submitted and evaluated!",
            dueToTimeout ? "info" : "success"
        );
        window.location.href = `/results.html?sessionId=${sessionData.id}`;
    } catch (err) {
        isSubmitting = false;
        closeSubmitModal();
        if (confirmBtn) {
            confirmBtn.disabled = false;
            confirmBtn.textContent = "Confirm & Submit";
        }
        if (openBtn) {
            openBtn.disabled = false;
            openBtn.textContent = "Submit Interview";
        }
        showToast(err.message, "error");
    }
}

function updateWordCount(text) {
    const words = text.trim() ? text.trim().split(/\s+/).length : 0;
    const el = document.getElementById("word-count");
    if (el) el.textContent = `${words} word${words === 1 ? "" : "s"}`;
}

function setSaveStatus(text) {
    const el = document.getElementById("save-status");
    if (el) el.textContent = text;
}

initLiveInterview();
