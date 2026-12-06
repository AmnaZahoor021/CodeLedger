"use strict";

document.addEventListener("DOMContentLoaded", async function () {
    const API = window.CodeLedgerAPI;
    const params = new URLSearchParams(window.location.search);

    const projectId = params.get("projectId");
    const submissionId = params.get("submissionId");
    const reviewId = params.get("reviewId");
    const findingIndex = Number(params.get("findingIndex"));

    const title = document.getElementById("detailBugTitle");
    const category = document.getElementById("detailBugCategory");
    const severity = document.getElementById("detailSeverity");
    const description = document.getElementById("detailDescription");
    const file = document.getElementById("detailFile");
    const line = document.getElementById("detailLine");
    const date = document.getElementById("detailDate");
    const summary = document.getElementById("aiExplanation");
    const recommendation = document.getElementById("suggestedFix");
    const copyButton = document.getElementById("copyFixBtn");

    function showError(message) {
        title.textContent = "Finding Unavailable";
        category.textContent = "Unable to load the requested review finding.";
        description.textContent = message;
        severity.textContent = "—";
        file.textContent = "—";
        line.textContent = "—";
        date.textContent = "—";
        summary.textContent = "No review summary is available.";
        recommendation.textContent = "No recommendation is available.";
        copyButton.disabled = true;
    }

    function formatDate(value) {
        if (!value) return "—";

        const parsed = new Date(value);
        if (Number.isNaN(parsed.getTime())) return "—";

        return parsed.toLocaleString(undefined, {
            year: "numeric",
            month: "short",
            day: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    function categoryFor(ruleCode) {
        const code = String(ruleCode || "").toUpperCase();

        if (code.includes("SEC")) return "Security";
        if (code.includes("PERF")) return "Performance";
        if (code.includes("STYLE") || code.includes("FORMAT")) return "Code Style";
        return "Code Quality";
    }

    if (!API || !API.getToken()) {
        window.location.replace("login.html");
        return;
    }

    const user = API.getUser();
    if (user) {
        const name = document.querySelector(".dashboard-user h6");
        const avatar = document.querySelector(".dashboard-user .user-avatar");

        if (name) name.textContent = user.name || user.email || "Developer";
        if (avatar) {
            avatar.textContent =
                (user.name || user.email || "D").trim().charAt(0).toUpperCase();
        }
    }

    if (
        !projectId ||
        !submissionId ||
        !reviewId ||
        !Number.isInteger(findingIndex) ||
        findingIndex < 0
    ) {
        showError("The finding link is incomplete. Return to Bug Reports and select a finding.");
        return;
    }

    try {
        const [submissions, review] = await Promise.all([
            API.request(`/projects/${encodeURIComponent(projectId)}/submissions`),
            API.request(
                `/projects/${encodeURIComponent(projectId)}/submissions/${encodeURIComponent(submissionId)}/reviews/${encodeURIComponent(reviewId)}`
            )
        ]);

        if (!Array.isArray(submissions)) {
            throw new Error("The server returned an unexpected submissions response.");
        }

        const submission = submissions.find(
            item => String(item.id) === String(submissionId)
        );

        if (!submission) {
            throw new Error("The related submission could not be found.");
        }

        const findings = Array.isArray(review.findings)
            ? review.findings
            : [];

        const finding = findings[findingIndex];

        if (!finding) {
            throw new Error("This finding does not exist in the selected review.");
        }

        const ruleCode = finding.ruleCode || "Unspecified rule";

        title.textContent = finding.title || ruleCode;
        category.textContent = `${categoryFor(ruleCode)} · ${ruleCode}`;

        severity.textContent = finding.severity || "Unspecified";
        severity.className =
            "severity-badge severity-" +
            String(finding.severity || "unspecified")
                .toLowerCase()
                .replace(/[^a-z0-9-]/g, "");

        description.textContent =
            finding.description || "No description was provided.";

        file.textContent = submission.fileName || "Unknown file";
        line.textContent =
            finding.lineNumber === null || finding.lineNumber === undefined
                ? "Not specified"
                : String(finding.lineNumber);

        date.textContent = formatDate(review.createdAt);
        summary.textContent = review.summary || "No review summary was provided.";

        recommendation.textContent =
            finding.recommendation || "No recommendation was provided.";

        copyButton.disabled = !finding.recommendation;

        copyButton.addEventListener("click", async function () {
            try {
                await navigator.clipboard.writeText(
                    finding.recommendation || ""
                );

                copyButton.textContent = "Copied!";
                setTimeout(() => {
                    copyButton.textContent = "Copy Recommendation";
                }, 2000);
            } catch (error) {
                copyButton.textContent = "Copy Failed";
            }
        });

    } catch (error) {
        console.error("Unable to load finding details:", error);

        if (/unauthorized|authentication|jwt|token expired|forbidden/i.test(error.message)) {
            API.clearSession();
            window.location.replace("login.html");
            return;
        }

        showError(error.message || "Unable to load finding details.");
    }
});
