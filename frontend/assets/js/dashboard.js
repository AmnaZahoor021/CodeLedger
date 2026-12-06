"use strict";

document.addEventListener("DOMContentLoaded", async function () {
    const API = window.CodeLedgerAPI;

    if (!API || !API.getToken()) {
        window.location.replace("login.html");
        return;
    }

    const $ = (selector, parent = document) =>
        parent.querySelector(selector);

    const setText = (element, value) => {
        if (element) element.textContent = value;
    };

    function createCell(value) {
        const cell = document.createElement("td");
        cell.textContent = value ?? "—";
        return cell;
    }

    function showMessage(message, type = "info") {
        let notice = $("#dashboardNotice");

        if (!notice) {
            notice = document.createElement("div");
            notice.id = "dashboardNotice";
            notice.className = "alert mb-3";
            $(".dashboard-main").prepend(notice);
        }

        notice.className = `alert alert-${type} mb-3`;
        notice.textContent = message;
    }

    function formatDate(value) {
        if (!value) return "—";

        const date = new Date(value);

        return Number.isNaN(date.getTime())
            ? "—"
            : date.toLocaleDateString();
    }

    function severityName(value) {
        return String(value || "LOW").toUpperCase();
    }

    function severityRank(value) {
        return {
            CRITICAL: 1,
            HIGH: 2,
            MEDIUM: 3,
            LOW: 4
        }[severityName(value)] || 5;
    }

    function renderStatistics(data) {
        const section = $(".dashboard-stats");

        if (!section) return;

        document.querySelectorAll(".dashboard-stats")
            .forEach((item, index) => {
                if (index > 0) item.remove();
            });

        section.replaceChildren();

        const cards = [
            ["Projects", data.projects.length, "Your workspaces", "purple"],
            ["Code Submissions", data.submissions.length, "Submitted files", "blue"],
            ["Completed Reviews", data.reviews.length, "Code reviews", "green"],
            ["Total Findings", data.findings.length, "Detected issues", "orange"],
            ["Critical Findings", data.counts.CRITICAL, "Highest priority", "red"],
            ["High Findings", data.counts.HIGH, "High priority", "orange"],
            ["Medium Findings", data.counts.MEDIUM, "Medium priority", "yellow"],
            ["Low Findings", data.counts.LOW, "Low priority", "blue"]
        ];

        cards.forEach(([label, value, description, color]) => {
            const card = document.createElement("div");
            card.className = "stat-card";

            const icon = document.createElement("div");
            icon.className = `stat-icon ${color}`;
            const iconPaths = {
                "Projects": '<path d="M3 7.5A2.5 2.5 0 0 1 5.5 5H10l2 2h6.5A2.5 2.5 0 0 1 21 9.5v8a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 17.5z"/><path d="M3 10h18"/>',
                "Code Submissions": '<path d="m8 7-5 5 5 5"/><path d="m16 7 5 5-5 5"/><path d="m14 4-4 16"/>',
                "Completed Reviews": '<circle cx="12" cy="12" r="9"/><path d="m8 12 2.5 2.5L16 9"/>',
                "Total Findings": '<circle cx="12" cy="12" r="9"/><path d="M12 7v6"/><path d="M12 16.5h.01"/>',
                "Critical Findings": '<path d="M12 3 22 20H2z"/><path d="M12 9v5"/><path d="M12 17h.01"/>',
                "High Findings": '<path d="M12 3 22 20H2z"/><path d="M12 9v5"/><path d="M12 17h.01"/>',
                "Medium Findings": '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
                "Low Findings": '<circle cx="12" cy="12" r="9"/><path d="M8 12h8"/>'
            };

            icon.innerHTML = `<svg viewBox="0 0 24 24" aria-hidden="true">${iconPaths[label] || iconPaths["Total Findings"]}</svg>`;

            const content = document.createElement("div");

            const title = document.createElement("p");
            title.textContent = label;

            const number = document.createElement("h3");
            number.textContent = value;

            const small = document.createElement("small");
            small.textContent = description;

            content.append(title, number, small);
            card.append(icon, content);
            section.appendChild(card);
        });
    }

    function renderFindings(findings) {
        const table = $(".priority-panel table");
        const body = $("tbody", table);

        if (!body) return;

        const heading = $("thead tr", table);

        if (heading) {
            heading.replaceChildren();

            ["Priority", "Finding", "Project", "Severity", "Rule", "Line"]
                .forEach(label => {
                    const th = document.createElement("th");
                    th.textContent = label;
                    heading.appendChild(th);
                });
        }

        body.replaceChildren();

        const sorted = [...findings].sort(
            (a, b) => severityRank(a.severity) - severityRank(b.severity)
        ).slice(0, 10);

        const badge = $(".priority-panel .panel-badge");

        setText(
            badge,
            `${findings.length} finding${findings.length === 1 ? "" : "s"}`
        );

        if (sorted.length === 0) {
            const row = document.createElement("tr");
            const cell = document.createElement("td");

            cell.colSpan = 6;
            cell.className = "text-center py-5";
            cell.textContent = "No findings yet. Submit code to begin your first review.";

            row.appendChild(cell);
            body.appendChild(row);
            return;
        }

        sorted.forEach((finding, index) => {
            const row = document.createElement("tr");

            row.append(
                createCell(index + 1),
                createCell(finding.title || finding.description),
                createCell(finding.projectName),
                createCell(severityName(finding.severity)),
                createCell(finding.ruleCode),
                createCell(finding.lineNumber ?? "—")
            );

            body.appendChild(row);
        });
    }

    function renderRecentReviews(reviews) {
        const panels = document.querySelectorAll(".dashboard-panel");

        const panel = [...panels].find(item =>
            $("h3", item)?.textContent.includes("Recent Code Reviews")
        );

        if (!panel) return;

        const table = $("table", panel);
        const heading = $("thead tr", table);
        const body = $("tbody", table);

        if (!table || !body) return;

        if (heading) {
            heading.replaceChildren();

            ["Project", "File", "Language", "Date", "Findings", "Quality"]
                .forEach(label => {
                    const th = document.createElement("th");
                    th.textContent = label;
                    heading.appendChild(th);
                });
        }

        body.replaceChildren();

        const recent = [...reviews]
            .sort((a, b) =>
                new Date(b.review.createdAt) - new Date(a.review.createdAt)
            )
            .slice(0, 8);

        if (recent.length === 0) {
            const row = document.createElement("tr");
            const cell = document.createElement("td");

            cell.colSpan = 6;
            cell.className = "text-center py-5";
            cell.textContent = "No code reviews yet. Submit code to get started.";

            row.appendChild(cell);
            body.appendChild(row);
            return;
        }

        recent.forEach(item => {
            const row = document.createElement("tr");

            row.append(
                createCell(item.projectName),
                createCell(item.fileName),
                createCell(item.language),
                createCell(formatDate(item.review.createdAt)),
                createCell(item.review.findings?.length ?? 0),
                createCell(`${item.review.qualityScore ?? "—"}/100`)
            );

            body.appendChild(row);
        });
    }

    function renderHealth(data) {
        const panels = document.querySelectorAll(".dashboard-panel");

        const panel = [...panels].find(item =>
            $("h3", item)?.textContent.includes("Code Health Overview")
        );

        if (!panel) return;

        const debts = Array.isArray(data.debts) ? data.debts : [];

        // Use backend averages, weighted by reviewed submissions.
        const reviewedProjects = debts.filter(item =>
            Number.isFinite(item.averageQualityScore) &&
            Number.isFinite(item.reviewedSubmissions) &&
            item.reviewedSubmissions > 0
        );

        const totalReviewed = reviewedProjects.reduce(
            (sum, item) => sum + item.reviewedSubmissions, 0
        );

        const average = totalReviewed > 0
            ? Math.round(
                reviewedProjects.reduce(
                    (sum, item) =>
                        sum + item.averageQualityScore * item.reviewedSubmissions,
                    0
                ) / totalReviewed
            )
            : null;

        setText(
            $(".health-score h2", panel),
            average === null ? "—/100" : `${average}/100`
        );

        setText(
            $(".health-circle", panel),
            average === null ? "—" : `${average}%`
        );

        setText(
            $(".health-badge", panel),
            average === null ? "Not analyzed" : "Review data available"
        );

        setText(
            $("p", $(".section-heading", panel)),
            average === null
                ? "Available after your first code review."
                : "Weighted average of the latest reviews for each submission."
        );

        const totalDebt = debts.reduce(
            (sum, item) => sum + (Number(item.debtPoints) || 0), 0
        );

        const debtLevel = totalDebt >= 100
            ? "CRITICAL"
            : totalDebt >= 50
                ? "HIGH"
                : totalDebt >= 20
                    ? "MODERATE"
                    : "LOW";

        panel.querySelectorAll(".health-item").forEach(item => item.remove());

        const debtInfo = document.createElement("div");
        debtInfo.className = "health-item";

        const label = document.createElement("div");

        const name = document.createElement("span");
        name.textContent = "Technical debt";

        const value = document.createElement("strong");
        value.textContent = `${totalDebt} points`;

        label.append(name, value);

        const detail = document.createElement("p");
        detail.textContent = `Overall debt level: ${debtLevel}`;

        debtInfo.append(label, detail);
        panel.appendChild(debtInfo);
    }

    async function loadDashboard() {
        showMessage("Loading your CodeLedger workspace...");

        const projects = await API.request("/projects");

        const projectData = await Promise.all(
            projects.map(async project => {
                const [submissions, debt] = await Promise.all([
                    API.request(`/projects/${project.id}/submissions`),
                    API.request(`/projects/${project.id}/technical-debt`)
                ]);

                return { project, submissions, debt };
            })
        );

        const reviewRequests = [];

        projectData.forEach(({ project, submissions }) => {
            submissions.forEach(submission => {
                reviewRequests.push(
                    API.request(
                        `/projects/${project.id}/submissions/${submission.id}/reviews`
                    ).then(reviews => ({
                        project,
                        submission,
                        reviews
                    }))
                );
            });
        });

        const reviewData = await Promise.all(reviewRequests);

        const reviews = [];
        const findings = [];

        reviewData.forEach(({ project, submission, reviews: submissionReviews }) => {
            submissionReviews.forEach(review => {
                reviews.push({
                    projectName: project.name,
                    fileName: submission.fileName,
                    language: submission.language,
                    review
                });

                (review.findings || []).forEach(finding => {
                    findings.push({
                        ...finding,
                        projectName: project.name,
                        fileName: submission.fileName
                    });
                });
            });
        });

        const counts = {
            CRITICAL: 0,
            HIGH: 0,
            MEDIUM: 0,
            LOW: 0
        };

        findings.forEach(finding => {
            const severity = severityName(finding.severity);

            if (Object.hasOwn(counts, severity)) {
                counts[severity]++;
            }
        });

        const data = {
            projects,
            submissions: projectData.flatMap(item => item.submissions),
            reviews,
            findings,
            counts,
            debts: projectData.map(item => item.debt)
        };

        renderStatistics(data);
        renderFindings(findings);
        renderRecentReviews(reviews);
        renderHealth(data);

        const notice = $("#dashboardNotice");
        if (notice) notice.remove();
    }

    // Current date
    const dateElement = $("#dashboardDate");

    if (dateElement) {
        setText(dateElement, new Date().toLocaleDateString("en-US", {
            weekday: "long",
            year: "numeric",
            month: "long",
            day: "numeric"
        }));
    }

    // Logged-in user
    const user = API.getUser();

    if (user) {
        setText($(".dashboard-user h6"), user.name);
        setText($(".user-avatar"), (user.name || "U").charAt(0).toUpperCase());
    }

    // Correct workspace branding
    setText($(".sidebar-logo h4"), "CodeLedger");
    setText($(".sidebar-logo .brand-mark"), "</>");

    const welcomeTag = $(".welcome-tag");
    setText(welcomeTag, "CODE REVIEW & QUALITY");

    const welcomeDescription = $(".dashboard-welcome p");
    setText(
        welcomeDescription,
        "Review code quality, identify security issues and manage technical debt."
    );

    // Load real backend data
    try {
        await loadDashboard();
    } catch (error) {
        if (String(error.message).includes("401") ||
            String(error.message).toLowerCase().includes("unauthorized")) {
            API.clearSession();
            window.location.replace("login.html");
            return;
        }

        showMessage(error.message, "danger");
    }
});
