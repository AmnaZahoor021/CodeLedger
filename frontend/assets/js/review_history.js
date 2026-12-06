"use strict";

document.addEventListener("DOMContentLoaded", async function () {
    const API = window.CodeLedgerAPI;

    const cardsContainer = document.getElementById("reviewCards");
    const searchInput = document.getElementById("reviewSearch");
    const emptyMessage = document.getElementById("emptyReviewMessage");

    const dialog = document.getElementById("reviewDetailsDialog");
    const dialogTitle = document.getElementById("reviewDialogTitle");
    const dialogMeta = document.getElementById("reviewDialogMeta");
    const dialogContent = document.getElementById("reviewDialogContent");
    const closeDialog = document.getElementById("closeReviewDialog");

    if (!API || !API.getToken()) {
        window.location.replace("login.html");
        return;
    }

    let reviewRows = [];

    function element(tag, className, text) {
        const node = document.createElement(tag);
        if (className) node.className = className;
        if (text !== undefined) node.textContent = text;
        return node;
    }

    function formatDate(value) {
        if (!value) return "Date unavailable";

        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return "Date unavailable";

        return date.toLocaleString(undefined, {
            dateStyle: "medium",
            timeStyle: "short"
        });
    }

    function normalizeSeverity(value) {
        const severity = String(value || "").toUpperCase();
        return ["CRITICAL", "HIGH", "MEDIUM", "LOW"].includes(severity)
            ? severity
            : "OTHER";
    }

    function getSeverityCounts(findings) {
        const counts = {
            CRITICAL: 0,
            HIGH: 0,
            MEDIUM: 0,
            LOW: 0,
            OTHER: 0
        };

        findings.forEach(finding => {
            counts[normalizeSeverity(finding.severity)]++;
        });

        return counts;
    }

    function updateSummary() {
        document.getElementById("totalReviews").textContent = reviewRows.length;
        document.getElementById("completedReviews").textContent =
            reviewRows.filter(row => row.review).length;
        document.getElementById("pendingReviews").textContent =
            reviewRows.filter(row => !row.review).length;
    }

    function showReviewDetails(row) {
        if (!row.review) return;

        const review = row.review;
        const findings = Array.isArray(review.findings) ? review.findings : [];

        dialogTitle.textContent = row.fileName;
        dialogMeta.textContent =
            `${row.projectName} · ${row.language} · ${formatDate(review.createdAt)}`;

        dialogContent.replaceChildren();

        const overview = element("section", "review-detail-overview");

        overview.append(
            element("span", "detail-label", "QUALITY SCORE"),
            element("strong", "detail-score", `${review.qualityScore ?? "—"}/100`),
            element("p", "detail-summary",
                review.summary || "No review summary available.")
        );

        dialogContent.appendChild(overview);

        const counts = getSeverityCounts(findings);
        const severitySection = element("section", "detail-severity-section");
        severitySection.appendChild(element("h4", "", "Finding Breakdown"));

        const severityGrid = element("div", "detail-severity-grid");

        ["CRITICAL", "HIGH", "MEDIUM", "LOW", "OTHER"].forEach(severity => {
            const item = element("div", `detail-severity ${severity.toLowerCase()}`);
            item.append(
                element("strong", "", counts[severity]),
                element("span", "", severity === "OTHER" ? "Other" : severity)
            );
            severityGrid.appendChild(item);
        });

        severitySection.appendChild(severityGrid);
        dialogContent.appendChild(severitySection);

        dialogContent.appendChild(element(
            "h4",
            "findings-heading",
            `Detailed Findings (${findings.length})`
        ));

        if (!findings.length) {
            dialogContent.appendChild(
                element("p", "no-findings", "No issues were reported in this review.")
            );
        }

        findings.forEach((finding, index) => {
            const severity = normalizeSeverity(finding.severity);
            const card = element("article", `finding-detail-card ${severity.toLowerCase()}`);

            card.appendChild(element("span", "finding-severity", severity));
            card.appendChild(element("h5", "", `${index + 1}. ${finding.title || "Untitled finding"}`));
            card.appendChild(element(
                "p",
                "finding-line",
                `File: ${row.fileName} · Line: ${finding.lineNumber ?? "Not specified"}`
            ));
            card.appendChild(element(
                "p",
                "finding-description",
                finding.description || "No description available."
            ));
            card.appendChild(element("h6", "", "Recommendation"));
            card.appendChild(element(
                "p",
                "finding-recommendation",
                finding.recommendation || "No recommendation provided."
            ));

            dialogContent.appendChild(card);
        });

        if (!dialog.open) dialog.showModal();
    }

    function createReviewCard(row) {
        const card = element("article", "review-entry-card");

        const header = element("div", "review-entry-header");
        const identity = element("div", "review-entry-identity");

        identity.append(
            element("span", "review-project-name", row.projectName),
            element("h4", "review-file-name", row.fileName),
            element("span", "review-entry-meta", `${row.language} · ${row.date}`)
        );

        header.appendChild(identity);

        if (row.review) {
            const score = Number(row.review.qualityScore);
            const scoreBox = element("div", "review-score-box");
            scoreBox.append(
                element("strong", "", Number.isFinite(score) ? `${score}/100` : "N/A"),
                element("span", "", "Quality score")
            );
            header.appendChild(scoreBox);
        } else {
            header.appendChild(element("span", "review-status status-pending", "Pending"));
        }

        card.appendChild(header);

        if (row.review) {
            const findings = Array.isArray(row.review.findings)
                ? row.review.findings
                : [];

            const counts = getSeverityCounts(findings);
            const breakdown = element("div", "review-severity-breakdown");

            ["CRITICAL", "HIGH", "MEDIUM", "LOW"].forEach(severity => {
                const badge = element(
                    "span",
                    `severity-badge ${severity.toLowerCase()}`,
                    `${severity}: ${counts[severity]}`
                );
                breakdown.appendChild(badge);
            });

            if (counts.OTHER) {
                breakdown.appendChild(
                    element("span", "severity-badge other", `OTHER: ${counts.OTHER}`)
                );
            }

            card.appendChild(breakdown);
            card.appendChild(element(
                "p",
                "review-entry-summary",
                row.review.summary || "No review summary available."
            ));

            const button = element("button", "view-review-btn", "View Full Review");
            button.type = "button";
            button.addEventListener("click", () => showReviewDetails(row));
            card.appendChild(button);
        } else {
            card.appendChild(element(
                "p",
                "review-entry-summary",
                "This submission has not been reviewed yet."
            ));
            card.appendChild(element("span", "review-status status-pending", "Awaiting review"));
        }

        return card;
    }

    function displayReviews() {
        const query = searchInput.value.trim().toLowerCase();

        const filtered = reviewRows.filter(row =>
            [row.projectName, row.fileName, row.language, row.reviewId]
                .some(value => String(value).toLowerCase().includes(query))
        );

        cardsContainer.replaceChildren();

        filtered.forEach(row => {
            cardsContainer.appendChild(createReviewCard(row));
        });

        emptyMessage.hidden = filtered.length > 0;
        emptyMessage.textContent = query
            ? "No reviews match your search."
            : "No submissions or reviews found yet.";
    }

    async function loadReviewHistory() {
        emptyMessage.hidden = false;
        emptyMessage.textContent = "Loading your review history...";

        try {
            const projects = await API.request("/projects");

            if (!Array.isArray(projects)) {
                throw new Error("Unexpected project data received.");
            }

            const submissionsByProject = await Promise.all(
                projects.map(async project => {
                    const submissions = await API.request(
                        `/projects/${project.id}/submissions`
                    );

                    return {
                        project,
                        submissions: Array.isArray(submissions) ? submissions : []
                    };
                })
            );

            const records = submissionsByProject.flatMap(item =>
                item.submissions.map(submission => ({
                    project: item.project,
                    submission
                }))
            );

            const recordsWithReviews = await Promise.all(
                records.map(async record => {
                    const { project, submission } = record;

                    const reviews = await API.request(
                        `/projects/${project.id}/submissions/${submission.id}/reviews`
                    );

                    return {
                        project,
                        submission,
                        reviews: Array.isArray(reviews) ? reviews : []
                    };
                })
            );

            reviewRows = [];

            recordsWithReviews.forEach(({ project, submission, reviews }) => {
                const common = {
                    projectName: project.name || "Unnamed Project",
                    fileName: submission.fileName || "Unknown file",
                    language: submission.language || "Unknown",
                    submissionDate: submission.submittedAt
                };

                if (!reviews.length) {
                    reviewRows.push({
                        ...common,
                        reviewId: "—",
                        date: formatDate(submission.submittedAt),
                        review: null
                    });
                    return;
                }

                reviews.forEach(review => {
                    reviewRows.push({
                        ...common,
                        reviewId: `REV-${review.id}`,
                        date: formatDate(review.createdAt),
                        review
                    });
                });
            });

            reviewRows.sort((a, b) => {
                const dateA = new Date(a.review?.createdAt || a.submissionDate || 0);
                const dateB = new Date(b.review?.createdAt || b.submissionDate || 0);
                return dateB - dateA;
            });

            updateSummary();
            displayReviews();

        } catch (error) {
            console.error("Unable to load review history:", error);

            if (/unauthorized|authentication|jwt|token expired|forbidden/i.test(error.message)) {
                API.clearSession();
                window.location.replace("login.html");
                return;
            }

            cardsContainer.replaceChildren();
            emptyMessage.hidden = false;
            emptyMessage.textContent =
                error.message || "Unable to load review history.";
        }
    }

    searchInput.addEventListener("input", displayReviews);

    closeDialog.addEventListener("click", () => dialog.close());

    dialog.addEventListener("click", event => {
        if (event.target === dialog) dialog.close();
    });

    await loadReviewHistory();
});
