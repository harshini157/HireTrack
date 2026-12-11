const A = "/api";

let C = [], R = [], I = [], F = [];
let myInterviews = [];
let currentUser = null;

// ---------------- API HELPER ----------------

async function api(path, opt = {}) {
    const res = await fetch(A + path, {
        credentials: "same-origin",
        headers: { "Content-Type": "application/json" },
        ...opt
    });

    if (!res.ok) {
        let message = await res.text();

        try {
            const data = JSON.parse(message);
            message = data.detail || data.message || data.error || message;
        } catch {}

        throw Error(message || "Request failed");
    }

    if (res.status === 204) return null;

    return res.json();
}

// ---------------- COMMON HELPERS ----------------

function esc(x) {
    return String(x ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    }[c]));
}

function date(v) {
    return v
        ? new Date(v).toLocaleString([], {
            dateStyle: "medium",
            timeStyle: "short"
        })
        : "—";
}

function pill(s) {
    return `<span class="pill ${esc((s || "").toLowerCase())}">${esc(s)}</span>`;
}

function opts(items, label, empty) {
    return `<option value="">${empty}</option>` +
        items.map(x =>
            `<option value="${x.id}">${esc(label(x))}</option>`
        ).join("");
}

function showNotice(id, message, type = "success") {
    const n = document.getElementById(id);
    if (!n) return;

    n.className = "alert alert-" + type;
    n.textContent = message;

    setTimeout(() => n.classList.add("d-none"), 5000);
}

function notice(message, type = "success") {
    showNotice("notice", message, type);
}

// ---------------- SCREEN MANAGEMENT ----------------

function showLogin() {
    document.getElementById("loginScreen").classList.remove("d-none");
    document.getElementById("hrApp").classList.add("d-none");
    document.getElementById("interviewerApp").classList.add("d-none");
}

function showHR(user) {
    currentUser = user;

    document.getElementById("loginScreen").classList.add("d-none");
    document.getElementById("interviewerApp").classList.add("d-none");
    document.getElementById("hrApp").classList.remove("d-none");

    document.getElementById("currentUser").textContent =
        user.name || user.fullName || user.userName || "HR Admin";

    show("dashboard");
}

function showInterviewer(user) {
    currentUser = user;

    document.getElementById("loginScreen").classList.add("d-none");
    document.getElementById("hrApp").classList.add("d-none");
    document.getElementById("interviewerApp").classList.remove("d-none");

    document.getElementById("interviewerName").textContent =
        user.name || user.fullName || user.userName || "Interviewer";

    loadMyInterviews();
}

// ---------------- LOGIN ----------------

document.getElementById("loginForm").addEventListener("submit", async e => {
    e.preventDefault();

    const errorBox = document.getElementById("loginError");
    const loginBtn = document.getElementById("loginBtn");

    errorBox.classList.add("d-none");
    loginBtn.disabled = true;
    loginBtn.textContent = "Signing in...";

    const form = new FormData(e.target);

    const credentials = {
        email: form.get("email"),
        password: form.get("password")
    };

    try {
        await api("/auth/login", {
            method: "POST",
            body: JSON.stringify(credentials)
        });

        const user = await api("/auth/me");

        const role = String(user.role || user.userRole || "")
            .replace(/^ROLE_/, "")
            .toUpperCase();

        if (role === "HR") {
            showHR(user);
        } else if (role === "INTERVIEWER") {
            showInterviewer(user);
        } else {
            throw Error("Your account does not have a valid role.");
        }

        e.target.reset();

    } catch (error) {
        errorBox.textContent = error.message || "Login failed.";
        errorBox.classList.remove("d-none");
    } finally {
        loginBtn.disabled = false;
        loginBtn.textContent = "Sign in";
    }
});

// ---------------- SESSION CHECK ----------------

async function checkSession() {
    try {
        const user = await api("/auth/me");

        const role = String(user.role || user.userRole || "")
            .replace(/^ROLE_/, "")
            .toUpperCase();

        if (role === "HR") {
            showHR(user);
        } else if (role === "INTERVIEWER") {
            showInterviewer(user);
        } else {
            showLogin();
        }

    } catch {
        showLogin();
    }
}

// ---------------- LOGOUT ----------------

async function logout() {
    try {
        await api("/auth/logout", { method: "POST" });
    } catch (error) {
        console.error("Logout request:", error);
    }

    currentUser = null;
    C = [];
    R = [];
    I = [];
    F = [];
    myInterviews = [];

    document.getElementById("loginForm").reset();
    document.getElementById("loginError").classList.add("d-none");

    showLogin();
}

document.getElementById("logoutBtn").addEventListener("click", logout);
document.getElementById("interviewerLogoutBtn").addEventListener("click", logout);

// ---------------- HR NAVIGATION ----------------

function show(v) {
    document.querySelectorAll("#hrApp .view").forEach(x =>
        x.classList.add("d-none")
    );

    document.getElementById("view-" + v).classList.remove("d-none");

    document.querySelectorAll("#hrApp .nav").forEach(x =>
        x.classList.toggle("active", x.dataset.view === v)
    );

    document.getElementById("title").textContent = ({
        dashboard: "Dashboard",
        candidates: "Candidates",
        interviewers: "Interviewers",
        interviews: "Interviews",
        feedback: "Feedback"
    })[v];

    refresh().catch(e => notice(e.message, "danger"));
}

document.querySelectorAll("#hrApp .nav").forEach(b => {
    b.addEventListener("click", () => show(b.dataset.view));
});

// ---------------- HR DATA ----------------

async function refresh() {
    [C, R, I, F] = await Promise.all([
        api("/candidates"),
        api("/interviewers"),
        api("/interviews"),
        api("/feedback")
    ]);

    render();
}

function render() {

    // Candidate list
    document.getElementById("candidateRows").innerHTML =
        C.length
            ? C.map(c => `
                <tr>
                    <td><b>${esc(c.fullName)}</b></td>
                    <td>${esc(c.email)}</td>
                    <td>${esc(c.jobRole)}</td>
                    <td>${pill(c.status)}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-primary"
                            onclick="editC(${c.id})">Edit</button>
                        <button class="btn btn-sm btn-outline-danger"
                            onclick="delC(${c.id})">Delete</button>
                    </td>
                </tr>
            `).join("")
            : `<tr><td colspan="5">No candidates yet.</td></tr>`;

    // HR interviewer list
    document.getElementById("hrInterviewerRows").innerHTML =
        R.length
            ? R.map(r => `
                <tr>
                    <td><b>${esc(r.fullName)}</b></td>
                    <td>${esc(r.email)}</td>
                    <td>${esc(r.specialization)}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-primary"
                            onclick="editR(${r.id})">Edit</button>
                        <button class="btn btn-sm btn-outline-danger"
                            onclick="delR(${r.id})">Delete</button>
                    </td>
                </tr>
            `).join("")
            : `<tr><td colspan="4">No interviewers yet.</td></tr>`;

    // HR interview list
    document.getElementById("interviewRows").innerHTML =
        I.length
            ? I.map(i => `
                <tr>
                    <td>
                        ${esc(i.candidate?.fullName)}
                        <br><small>${esc(i.candidate?.jobRole)}</small>
                    </td>
                    <td>${esc(i.interviewer?.fullName)}</td>
                    <td>${esc(i.roundName)}</td>
                    <td>
                        ${date(i.startTime)}
                        <br><small>to ${date(i.endTime)}</small>
                    </td>
                    <td>${pill(i.status)}</td>
                    <td>
                        ${i.status === "Scheduled"
                            ? `<button class="btn btn-sm btn-outline-primary"
                                onclick="setStatus(${i.id},'Completed')">Complete</button>
                               <button class="btn btn-sm btn-outline-danger"
                                onclick="setStatus(${i.id},'Cancelled')">Cancel</button>`
                            : "—"}
                    </td>
                </tr>
            `).join("")
            : `<tr><td colspan="6">No interviews scheduled yet.</td></tr>`;

    // Dropdowns
    document.getElementById("candidateId").innerHTML =
        opts(C, c => c.fullName + " — " + c.jobRole, "Choose candidate");

    document.getElementById("interviewerId").innerHTML =
        opts(R, r => r.fullName + " — " + r.specialization, "Choose interviewer");

    // Dashboard statistics
    const stats = [
        ["Candidates", C.length],
        ["Interviewers", R.length],
        ["All interviews", I.length],
        ["Upcoming", I.filter(i => i.status === "Scheduled").length]
    ];

    document.getElementById("stats").innerHTML =
        stats.map(s => `
            <div class="col-sm-6 col-xl-3">
                <div class="stat">
                    <small>${s[0]}</small>
                    <strong>${s[1]}</strong>
                </div>
            </div>
        `).join("");

    // Upcoming interviews
    document.getElementById("dashRows").innerHTML =
        I.filter(i => i.status === "Scheduled")
            .sort((a, b) => a.startTime.localeCompare(b.startTime))
            .slice(0, 6)
            .map(i => `
                <tr>
                    <td>${esc(i.candidate?.fullName)}</td>
                    <td>${esc(i.candidate?.jobRole)}</td>
                    <td>${esc(i.interviewer?.fullName)}</td>
                    <td>${date(i.startTime)}</td>
                    <td>${pill(i.status)}</td>
                </tr>
            `).join("") ||
        `<tr><td colspan="5">No upcoming interviews.</td></tr>`;

    // HR feedback list
    const feedbackRows = document.getElementById("feedbackRows");

    if (feedbackRows) {
        feedbackRows.innerHTML = F.length
            ? F.map(f => `
                <tr>
                    <td>${esc(f.interview?.candidate?.fullName)}</td>
                    <td>${esc(f.interview?.candidate?.jobRole)}</td>
                    <td>${esc(f.interviewer?.fullName)}</td>
                    <td>${esc(f.interview?.roundName)}</td>
                    <td>
                        Technical: ${esc(f.technicalRating)}/5<br>
                        Communication: ${esc(f.communicationRating)}/5<br>
                        Problem-solving: ${esc(f.problemSolvingRating)}/5
                    </td>
                    <td>${pill(f.recommendation)}</td>
                    <td>${esc(f.comments || "—")}</td>
                    <td>${date(f.submittedAt)}</td>
                </tr>
            `).join("")
            : `<tr><td colspan="8">No feedback submitted yet.</td></tr>`;
    }
}

// ---------------- CANDIDATE FORM ----------------

document.getElementById("candidateForm").onsubmit = async e => {
    e.preventDefault();

    try {
        await api("/candidates", {
            method: "POST",
            body: JSON.stringify(Object.fromEntries(new FormData(e.target)))
        });

        e.target.reset();
        await refresh();
        notice("Candidate saved.");

    } catch (error) {
        notice(error.message, "danger");
    }
};

// ---------------- INTERVIEWER FORM ----------------

document.getElementById("interviewerForm").onsubmit = async e => {
    e.preventDefault();

    try {
        await api("/interviewers", {
            method: "POST",
            body: JSON.stringify(Object.fromEntries(new FormData(e.target)))
        });

        e.target.reset();
        await refresh();
        notice("Interviewer saved. Their login account has also been created.");

    } catch (error) {
        notice(error.message, "danger");
    }
};

// ---------------- INTERVIEW FORM ----------------

document.getElementById("interviewForm").onsubmit = async e => {
    e.preventDefault();

    const d = Object.fromEntries(new FormData(e.target));

    const p = {
        candidate: { id: Number(d.candidateId) },
        interviewer: { id: Number(d.interviewerId) },
        roundName: d.roundName,
        startTime: d.startTime,
        endTime: d.endTime,
        mode: d.mode,
        meetingLink: d.meetingLink,
        status: "Scheduled"
    };

    try {
        await api("/interviews", {
            method: "POST",
            body: JSON.stringify(p)
        });

        e.target.reset();
        await refresh();
        notice("Interview scheduled successfully.");

    } catch (error) {
        notice(error.message, "danger");
    }
};

// ---------------- SEARCH ----------------

document.getElementById("search").oninput = e => {
    const q = e.target.value.toLowerCase();

    document.querySelectorAll("#candidateRows tr").forEach(tr => {
        tr.style.display =
            tr.textContent.toLowerCase().includes(q) ? "" : "none";
    });
};

// ---------------- INTERVIEW STATUS ----------------

async function setStatus(id, status) {
    try {
        await api(`/interviews/${id}/status`, {
            method: "PATCH",
            body: JSON.stringify({ status })
        });

        await refresh();
        notice("Interview status updated.");

    } catch (error) {
        notice(error.message, "danger");
    }
}

// ---------------- EDIT CANDIDATE ----------------

async function editC(id) {
    const c = C.find(x => x.id === id);

    if (!c) return;

    const fullName = prompt("Full name", c.fullName);
    if (fullName === null) return;

    const email = prompt("Email", c.email);
    if (email === null) return;

    const jobRole = prompt("Job role", c.jobRole);
    if (jobRole === null) return;

    const status = prompt("Status", c.status);
    if (status === null) return;

    try {
        await api(`/candidates/${id}`, {
            method: "PUT",
            body: JSON.stringify({ ...c, fullName, email, jobRole, status })
        });

        await refresh();
        notice("Candidate updated.");

    } catch (error) {
        notice(error.message, "danger");
    }
}

// ---------------- EDIT INTERVIEWER ----------------

async function editR(id) {
    const r = R.find(x => x.id === id);

    if (!r) return;

    const fullName = prompt("Name", r.fullName);
    if (fullName === null) return;

    const email = prompt("Email", r.email);
    if (email === null) return;

    const specialization = prompt("Specialization", r.specialization);
    if (specialization === null) return;

    try {
        await api(`/interviewers/${id}`, {
            method: "PUT",
            body: JSON.stringify({ ...r, fullName, email, specialization })
        });

        await refresh();
        notice("Interviewer updated.");

    } catch (error) {
        notice(error.message, "danger");
    }
}

// ---------------- DELETE CANDIDATE ----------------

async function delC(id) {
    if (!confirm("Delete candidate?")) return;

    try {
        await api(`/candidates/${id}`, { method: "DELETE" });
        await refresh();
        notice("Candidate deleted.");

    } catch (error) {
        notice(error.message, "danger");
    }
}

// ---------------- DELETE INTERVIEWER ----------------

async function delR(id) {
    if (!confirm("Delete interviewer?")) return;

    try {
        await api(`/interviewers/${id}`, { method: "DELETE" });
        await refresh();
        notice("Interviewer deleted.");

    } catch (error) {
        notice(error.message, "danger");
    }
}

// ---------------- INTERVIEWER PORTAL ----------------

async function loadMyInterviews() {
    const tbody = document.getElementById("interviewerRows");

    tbody.innerHTML =
        `<tr><td colspan="6">Loading your interviews...</td></tr>`;

    try {
        const interviews = await api("/interviewer/my-interviews");
        myInterviews = interviews;

        tbody.innerHTML = interviews.length
            ? interviews.map(i => `
                <tr>
                    <td>
                        <b>${esc(i.candidate?.fullName)}</b>
                        <br><small>${esc(i.candidate?.email)}</small>
                    </td>
                    <td>${esc(i.candidate?.jobRole)}</td>
                    <td>${esc(i.roundName)}</td>
                    <td>
                        ${date(i.startTime)}
                        <br><small>to ${date(i.endTime)}</small>
                    </td>
                    <td>
                        ${esc(i.mode)}
                        ${i.meetingLink
                            ? `<br><a href="${esc(i.meetingLink)}" target="_blank" rel="noopener noreferrer">Meeting link</a>`
                            : ""}
                    </td>
                    <td>${pill(i.status)}</td>
                </tr>
            `).join("")
            : `<tr><td colspan="6">No interviews assigned to you yet.</td></tr>`;

        // Only completed interviews can be selected for feedback.
        const feedbackInterviewSelect = document.getElementById("feedbackInterviewId");

        if (feedbackInterviewSelect) {
            const completedInterviews = interviews.filter(i => i.status === "Completed");

            feedbackInterviewSelect.innerHTML =
                `<option value="">Select a completed interview</option>` +
                completedInterviews.map(i => `
                    <option value="${i.id}">
                        ${esc(i.candidate?.fullName)} — ${esc(i.roundName)} — ${date(i.startTime)}
                    </option>
                `).join("");

            if (completedInterviews.length === 0) {
                feedbackInterviewSelect.innerHTML =
                    `<option value="">No completed interviews available</option>`;
            }
        }

    } catch (error) {
        tbody.innerHTML =
            `<tr><td colspan="6">Could not load interviews.</td></tr>`;

        showNotice("interviewerNotice", error.message, "danger");
    }
}


// ---------------- INTERVIEWER FEEDBACK SUBMISSION ----------------

const feedbackForm = document.getElementById("feedbackForm");

if (feedbackForm) {
    feedbackForm.addEventListener("submit", async e => {
        e.preventDefault();

        const submitButton = document.getElementById("submitFeedbackBtn");
        const formData = new FormData(feedbackForm);

        const feedback = {
                interviewId: Number(formData.get("interviewId")),
            technicalRating: Number(formData.get("technicalRating")),
            communicationRating: Number(formData.get("communicationRating")),
            problemSolvingRating: Number(formData.get("problemSolvingRating")),
            recommendation: formData.get("recommendation"),
            comments: formData.get("comments") || ""
        };

        if (!feedback.interviewId) {
            showNotice("feedbackFormNotice", "Please select a completed interview.", "warning");
            return;
        }

        submitButton.disabled = true;
        submitButton.textContent = "Submitting...";

        try {
            await api("/feedback", {
                method: "POST",
                body: JSON.stringify(feedback)
            });

            feedbackForm.reset();

            showNotice(
                "feedbackFormNotice",
                "Feedback submitted successfully.",
                "success"
            );

            await loadMyInterviews();

        } catch (error) {
            showNotice(
                "feedbackFormNotice",
                error.message || "Could not submit feedback.",
                "danger"
            );

        } finally {
            submitButton.disabled = false;
            submitButton.textContent = "Submit Feedback";
        }
    });
}

// ---------------- START APPLICATION ----------------

checkSession();