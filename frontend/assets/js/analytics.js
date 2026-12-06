document.addEventListener("DOMContentLoaded", async function () {
    const API = window.CodeLedgerAPI;

    const PALETTE = {
        white: "#FFFFFF",
        teal: "#367D8A",
        tealDark: "#285F6B",
        deep: "#133336",
        black: "#010001"
    };

    const charts = [];

    function toArray(data, keys = []) {
        if (Array.isArray(data)) return data;

        for (const key of keys) {
            if (Array.isArray(data?.[key])) return data[key];
        }

        return [];
    }

    function showMessage(message) {
        const note = document.querySelector(".analytics-note");
        if (note) note.textContent = message;
        console.info(message);
    }

    function normalizeSeverity(value) {
        const severity = String(value || "").trim().toUpperCase();

        if (severity.includes("CRITICAL")) return "Critical";
        if (severity.includes("HIGH")) return "High";
        if (severity.includes("MEDIUM")) return "Medium";
        if (severity.includes("LOW")) return "Low";

        return "Other";
    }

    function formatDate(value) {
        if (!value) return null;

        const date = new Date(value);
        return Number.isNaN(date.getTime()) ? null : date;
    }

    function createChart(canvasId, config) {
        const canvas = document.getElementById(canvasId);

        if (!canvas) return;

        const chart = new Chart(canvas, config);
        charts.push(chart);
    }

    function baseOptions() {
        return {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    labels: {
                        color: PALETTE.white,
                        usePointStyle: true,
                        padding: 20,
                        font: {
                            size: 12,
                            weight: "600"
                        },
                        boxWidth: 10,
                        boxHeight: 10
                    },
                    position: "bottom",
                    align: "center"
                },
                tooltip: {
                    backgroundColor: PALETTE.deep,
                    titleColor: PALETTE.white,
                    bodyColor: PALETTE.white,
                    borderColor: PALETTE.teal,
                    borderWidth: 1,
                    padding: 12
                }
            }
        };
    }

    async function loadAnalytics() {
        if (!API || !API.getToken || !API.getToken()) {
            window.location.href = "login.html";
            return;
        }

        if (typeof Chart === "undefined") {
            showMessage("Chart library could not be loaded. Please refresh the page.");
            return;
        }

        Chart.defaults.color = PALETTE.white;
        Chart.defaults.font.family = "Inter, system-ui, sans-serif";

        Chart.defaults.font.size = 13;

        // Draw actual values directly on doughnut segments and quality bars.
        if (!Chart.registry.plugins.get("codeledgerValueLabels")) {
            Chart.register({
                id: "codeledgerValueLabels",
                afterDatasetsDraw(chart) {
                    const ctx = chart.ctx;
                    ctx.save();
                    ctx.font = "600 12px Inter, system-ui, sans-serif";
                    ctx.textAlign = "center";
                    ctx.textBaseline = "middle";

                    if (chart.config.type === "bar") {
                        const meta = chart.getDatasetMeta(0);
                        meta.data.forEach((bar, index) => {
                            const value = chart.data.datasets[0].data[index];
                            if (value === null || value === undefined) return;
                            ctx.fillStyle = "#FFFFFF";
                            ctx.fillText(
                                Number(value).toFixed(0),
                                bar.x,
                                bar.y - 12
                            );
                        });
                    }

                    if (chart.config.type === "doughnut") {
                        const meta = chart.getDatasetMeta(0);
                        meta.data.forEach((arc, index) => {
                            const value = Number(chart.data.datasets[0].data[index]);
                            if (!value) return;
                            const point = arc.tooltipPosition();
                            ctx.fillStyle = "#FFFFFF";
                            ctx.font = "700 12px Inter, system-ui, sans-serif";
                            ctx.fillText(String(value), point.x, point.y);
                        });
                    }

                    ctx.restore();
                }
            });
        }

        try {
            const projectResponse = await API.request("/projects");
            const projects = toArray(projectResponse, ["projects", "content", "data"]);

            const reviewRecords = [];

            for (const project of projects) {
                if (!project.id) continue;

                const submissionResponse = await API.request(
                    `/projects/${project.id}/submissions`
                );

                const submissions = toArray(
                    submissionResponse,
                    ["submissions", "content", "data"]
                );

                for (const submission of submissions) {
                    if (!submission.id) continue;

                    const reviewResponse = await API.request(
                        `/projects/${project.id}/submissions/${submission.id}/reviews`
                    );

                    const reviews = toArray(
                        reviewResponse,
                        ["reviews", "content", "data"]
                    );

                    reviews.forEach(review => {
                        reviewRecords.push({
                            ...review,
                            projectName: project.name || "Unnamed Project",
                            fileName: submission.fileName || "Unknown file"
                        });
                    });
                }
            }

            // Select the newest review for each submission.
            const latestReviewBySubmission = new Map();

            reviewRecords.forEach(review => {
                const current = latestReviewBySubmission.get(review.submissionId);
                const reviewTime = formatDate(review.createdAt)?.getTime() ?? -Infinity;
                const currentTime = current
                    ? (formatDate(current.createdAt)?.getTime() ?? -Infinity)
                    : -Infinity;

                if (!current || reviewTime > currentTime) {
                    latestReviewBySubmission.set(review.submissionId, review);
                }
            });

            const latestReviewRecords = Array.from(
                latestReviewBySubmission.values()
            );

            // Historical finding records remain available for the activity chart.
            const findings = reviewRecords.flatMap(review =>
                (Array.isArray(review.findings) ? review.findings : []).map(finding => ({
                    ...finding,
                    reviewDate: formatDate(review.createdAt)
                }))
            );

            // Current snapshot: findings from the latest review of each submission.
            const latestFindings = latestReviewRecords.flatMap(review =>
                (Array.isArray(review.findings) ? review.findings : []).map(finding => ({
                    ...finding,
                    reviewDate: formatDate(review.createdAt)
                }))
            );

            const severityLabels = ["Critical", "High", "Medium", "Low", "Other"];
            const severityCounts = severityLabels.map(label =>
                latestFindings.filter(finding =>
                    normalizeSeverity(finding.severity) === label
                ).length
            );

            createChart("severityChart", {
                type: "doughnut",
                data: {
                    labels: severityLabels,
                    datasets: [{
                        data: severityCounts,
                        backgroundColor: [
                            "#367D8A",
                            "#285F6B",
                            "#133336",
                            "rgba(54, 125, 138, 0.55)",
                            "#FFFFFF"
                        ],
                        borderColor: PALETTE.deep,
                        borderWidth: 3,
                        hoverBorderColor: PALETTE.white,
                        hoverBorderWidth: 2,
                        hoverOffset: 8
                    }]
                },
                options: {
                    ...baseOptions(),
                    plugins: {
                        ...baseOptions().plugins,
                        legend: { display: false }
                    },
                    cutout: "62%",
                    layout: { padding: 14 }
                }
            });

            const qualityReviews = latestReviewRecords.filter(review =>
                review.qualityScore !== null &&
                review.qualityScore !== undefined &&
                Number.isFinite(Number(review.qualityScore))
            );

            createChart("resolutionChart", {
                type: "bar",
                data: {
                    labels: qualityReviews.map(review =>
                        `${review.projectName} · ${review.fileName}`
                    ),
                    datasets: [{
                        label: "Quality Score",
                        data: qualityReviews.map(review =>
                            Number(review.qualityScore)
                        ),
                        backgroundColor: PALETTE.teal,
                        borderColor: PALETTE.tealDark,
                        borderWidth: 1,
                        borderRadius: 5
                    }]
                },
                options: {
                    ...baseOptions(),
                    plugins: {
                        ...baseOptions().plugins,
                        legend: { display: false }
                    },
                    layout: { padding: { top: 22, right: 12 } },
                    scales: {
                        x: {
                            ticks: {
                                color: PALETTE.white,
                                autoSkip: true,
                                maxTicksLimit: 8,
                                maxRotation: 45,
                                minRotation: 0,
                                font: { size: 10, weight: "600" }
                            },
                            grid: { display: false }
                        },
                        y: {
                            beginAtZero: true,
                            suggestedMax: 100,
                            max: 100,
                            ticks: {
                                color: PALETTE.white,
                                stepSize: 10,
                                font: { size: 11, weight: "600" }
                            },
                            grid: {
                                color: "rgba(54, 125, 138, 0.40)",
                                lineWidth: 1
                            }
                        }
                    }
                }
            });

            const dates = [];

            for (let offset = 6; offset >= 0; offset--) {
                const date = new Date();
                date.setHours(0, 0, 0, 0);
                date.setDate(date.getDate() - offset);
                dates.push(date);
            }

            const dailyCounts = dates.map(date =>
                findings.filter(finding =>
                    finding.reviewDate &&
                    finding.reviewDate.toDateString() === date.toDateString()
                ).length
            );

            createChart("bugTrendChart", {
                type: "line",
                data: {
                    labels: dates.map(date =>
                        date.toLocaleDateString("en-US", { weekday: "short" })
                    ),
                    datasets: [{
                        label: "Findings Recorded",
                        data: dailyCounts,
                        borderColor: PALETTE.teal,
                        backgroundColor: "rgba(54, 125, 138, 0.20)",
                        borderWidth: 3,
                        fill: true,
                        tension: 0.35,
                        pointRadius: 4,
                        pointHoverRadius: 6,
                        pointBackgroundColor: PALETTE.teal,
                        pointBorderColor: PALETTE.white,
                        pointBorderWidth: 2
                    }]
                },
                options: {
                    ...baseOptions(),
                    plugins: {
                        ...baseOptions().plugins,
                        legend: { display: false }
                    },
                    scales: {
                        x: {
                            ticks: {
                                color: PALETTE.white,
                                font: { size: 11, weight: "600" }
                            },
                            grid: { display: false }
                        },
                        y: {
                            beginAtZero: true,
                            ticks: {
                                color: PALETTE.white,
                                precision: 0
                            },
                            grid: {
                                color: "rgba(54, 125, 138, 0.30)",
                                lineWidth: 1
                            }
                        }
                    }
                }
            });

            const averageScore = qualityReviews.length
                ? (
                    qualityReviews.reduce(
                        (total, review) => total + Number(review.qualityScore), 0
                    ) / qualityReviews.length
                ).toFixed(1)
                : "N/A";

            showMessage(
                `Based on ${reviewRecords.length} completed reviews. ` +
                `Latest review snapshot: ${latestReviewRecords.length} submissions, ` +
                `${latestFindings.length} findings. ` +
                `Average latest quality score: ${averageScore}/100.`
            );

        } catch (error) {
            console.error("Analytics loading failed:", error);
            showMessage(
                "Unable to load analytics. Check your connection and make sure the backend is running."
            );
        }
    }

    loadAnalytics();
});
