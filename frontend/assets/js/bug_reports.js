"use strict";

document.addEventListener("DOMContentLoaded", async function () {
    const API = window.CodeLedgerAPI;

    const tableBody = document.getElementById("bugTableBody");
    const searchInput = document.getElementById("bugSearch");
    const severityFilter = document.getElementById("severityFilter");
    const emptyMessage = document.getElementById("emptyBugMessage");
    const resultsCount = document.getElementById("resultsCount");

    if (!API || !API.getToken()) {
        window.location.replace("login.html");
        return;
    }

    let findings = [];

    function formatDate(value) {
        if (!value) return "—";
        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return "—";

        return date.toLocaleDateString(undefined, {
            year: "numeric",
            month: "short",
            day: "numeric"
        });
    }

    function addCell(row, value) {
        const cell = document.createElement("td");
        cell.textContent = value ?? "—";
        row.appendChild(cell);
        return cell;
    }

    function categoryFor(ruleCode) {
        const code = String(ruleCode || "").toUpperCase();

        if (code.includes("SEC")) return "Security";
        if (code.includes("PERF")) return "Performance";
        if (code.includes("STYLE") || code.includes("FORMAT")) return "Code Style";
        return "Code Quality";
    }

    function updateSummary() {
        const severity = value => String(value || "").toLowerCase();

        document.getElementById("totalReports").textContent = findings.length;
        document.getElementById("criticalReports").textContent =
            findings.filter(item => severity(item.finding.severity) === "critical").length;
        document.getElementById("highReports").textContent =
            findings.filter(item => severity(item.finding.severity) === "high").length;
        document.getElementById("otherReports").textContent =
            findings.filter(item => !["critical", "high"].includes(severity(item.finding.severity))).length;
    }

    function showMessage(message) {
        tableBody.replaceChildren();
        emptyMessage.textContent = message;
        emptyMessage.hidden = false;
        resultsCount.textContent = "0 findings";
    }

    function displayFindings() {
        const query = searchInput.value.trim().toLowerCase();
        const selectedSeverity = severityFilter.value.toLowerCase();

        const filtered = findings.filter(item => {
            const finding = item.finding;
            const searchable = [
                finding.title,
                finding.description,
                finding.ruleCode,
                item.projectName,
                item.fileName,
                categoryFor(finding.ruleCode)
            ].join(" ").toLowerCase();

            const matchesSearch = searchable.includes(query);
            const matchesSeverity =
                selectedSeverity === "all" ||
                String(finding.severity || "").toLowerCase() === selectedSeverity;

            return matchesSearch && matchesSeverity;
        });

        tableBody.replaceChildren();

        filtered.forEach(item => {
            const row = document.createElement("tr");
            addCell(row, item.finding.title || item.finding.ruleCode || "Untitled finding");
            addCell(row, `${item.projectName} / ${item.fileName}`);
            addCell(row, categoryFor(item.finding.ruleCode));

            const severityCell = addCell(row, item.finding.severity || "Unspecified");
            severityCell.classList.add("finding-severity");

            addCell(row, formatDate(item.review.createdAt));

            const actionCell = document.createElement("td");
            const button = document.createElement("a");
            button.className = "view-bug-btn";
            button.textContent = "View Details";

            const params = new URLSearchParams({
                projectId: item.projectId,
                submissionId: item.submissionId,
                reviewId: item.review.id,
                findingIndex: item.findingIndex
            });

            button.href = `bug_details.html?${params.toString()}`;
            actionCell.appendChild(button);
            row.appendChild(actionCell);
            tableBody.appendChild(row);
        });

        emptyMessage.hidden = filtered.length !== 0;
        if (filtered.length === 0) {
            emptyMessage.textContent = findings.length === 0
                ? "No findings have been reported by your completed code reviews yet."
                : "No findings match your search or severity filter.";
        }

        resultsCount.textContent =
            `Showing ${filtered.length} of ${findings.length} findings`;
    }

    async function loadFindings() {
        showMessage("Loading findings from your code reviews...");

        try {
            const projects = await API.request("/projects");

            if (!Array.isArray(projects)) {
                throw new Error("The server returned an unexpected projects response.");
            }

            const projectRecords = await Promise.all(projects.map(async project => {
                const submissions = await API.request(
                    `/projects/${project.id}/submissions`
                );

                return {
                    project,
                    submissions: Array.isArray(submissions) ? submissions : []
                };
            }));

            const submissionRecords = projectRecords.flatMap(record =>
                record.submissions.map(submission => ({
                    project: record.project,
                    submission
                }))
            );

            const reviewRecords = await Promise.all(submissionRecords.map(async record => {
                const reviews = await API.request(
                    `/projects/${record.project.id}/submissions/${record.submission.id}/reviews`
                );

                return {
                    ...record,
                    reviews: Array.isArray(reviews) ? reviews : []
                };
            }));

            findings = [];

            reviewRecords.forEach(record => {
                record.reviews.forEach(review => {
                    const reviewFindings = Array.isArray(review.findings)
                        ? review.findings
                        : [];

                    reviewFindings.forEach((finding, findingIndex) => {
                        findings.push({
                            projectId: record.project.id,
                            projectName: record.project.name || record.project.title || `Project ${record.project.id}`,
                            submissionId: record.submission.id,
                            fileName: record.submission.fileName || "Unknown file",
                            review,
                            finding,
                            findingIndex
                        });
                    });
                });
            });

            findings.sort((a, b) =>
                String(b.review.createdAt || "").localeCompare(String(a.review.createdAt || ""))
            );

            updateSummary();
            displayFindings();

        } catch (error) {
            console.error("Unable to load bug findings:", error);

            if (/unauthorized|authentication|jwt|token expired|forbidden/i.test(error.message)) {
                API.clearSession();
                window.location.replace("login.html");
                return;
            }

            showMessage(error.message || "Unable to load findings. Please try again.");
        }
    }

    searchInput.addEventListener("input", displayFindings);
    severityFilter.addEventListener("change", displayFindings);

    const user = API.getUser();
    if (user) {
        const name = document.querySelector(".dashboard-user h6");
        const avatar = document.querySelector(".dashboard-user .user-avatar");

        if (name) name.textContent = user.name || user.email || "Developer";
        if (avatar) avatar.textContent =
            (user.name || user.email || "D").trim().charAt(0).toUpperCase();
    }

    await loadFindings();
});
