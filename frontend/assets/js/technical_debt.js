(function () {
    "use strict";

    const API = window.CodeLedgerAPI;
    const message = document.getElementById("debtMessage");
    const dashboard = document.getElementById("debtDashboard");
    const refreshButton = document.getElementById("refreshDebt");

    function setText(id, value) {
        const element = document.getElementById(id);
        if (element) element.textContent = String(value);
    }

    function debtLevel(points) {
        if (points >= 100) return "CRITICAL";
        if (points >= 50) return "HIGH";
        if (points >= 20) return "MODERATE";
        return "LOW";
    }

    function addCell(row, value, className) {
        const cell = document.createElement("td");
        cell.textContent = value == null || value === "" ? "—" : String(value);
        if (className) cell.className = className;
        row.appendChild(cell);
        return cell;
    }

    function renderProjects(items) {
        const tbody = document.getElementById("debtProjectRows");
        tbody.replaceChildren();

        items.forEach(item => {
            const row = document.createElement("tr");
            addCell(row, item.projectName || "Unnamed project", "debt-project-name");
            addCell(row, item.debtPoints);

            const levelCell = document.createElement("td");
            const badge = document.createElement("span");
            badge.className = "debt-level";
            badge.textContent = item.debtLevel || debtLevel(Number(item.debtPoints) || 0);
            levelCell.appendChild(badge);
            row.appendChild(levelCell);

            addCell(row, item.totalFindings);
            addCell(row, `${item.reviewedSubmissions} / ${item.totalSubmissions}`);
            addCell(row, item.reviewedSubmissions > 0
                ? `${Number(item.averageQualityScore).toFixed(2)} / 100`
                : "No review data");
            addCell(row, item.trend === "INSUFFICIENT_DATA"
                ? "Insufficient data"
                : item.trend, "debt-trend");
            tbody.appendChild(row);
        });
    }

    async function loadDebt() {
        if (!API || !API.request) {
            message.textContent = "The CodeLedger API client is unavailable.";
            message.className = "debt-message error";
            return;
        }

        dashboard.hidden = true;
        message.hidden = false;
        message.className = "debt-message";
        message.textContent = "Loading your technical debt results...";
        refreshButton.disabled = true;

        try {
            const projects = await API.request("/projects");
            if (!Array.isArray(projects)) {
                throw new Error("The projects response was not in the expected format.");
            }

            const results = await Promise.all(projects.map(async project => {
                const debt = await API.request(
                    `/projects/${encodeURIComponent(project.id)}/technical-debt`
                );
                return { ...debt, projectName: debt.projectName || project.name };
            }));

            const sum = key => results.reduce(
                (total, item) => total + (Number(item[key]) || 0), 0
            );

            const totalPoints = sum("debtPoints");
            const totalFindings = sum("totalFindings");
            const totalReviewed = sum("reviewedSubmissions");
            const totalSubmissions = sum("totalSubmissions");

            setText("totalDebtPoints", totalPoints);
            setText("overallDebtLevel", debtLevel(totalPoints));
            setText("overallDebtDescription", "Based on combined project debt points");
            setText("totalDebtFindings", totalFindings);
            setText("totalReviewed", totalReviewed);
            setText("submissionCount", `${totalSubmissions} submissions across ${results.length} projects`);

            const critical = sum("criticalFindings");
            const high = sum("highFindings");
            const medium = sum("mediumFindings");
            const low = sum("lowFindings");

            setText("criticalCount", critical);
            setText("highCount", high);
            setText("mediumCount", medium);
            setText("lowCount", low);

            setText("criticalDebtCalculation", `${critical} × 25 = ${critical * 25}`);
            setText("highDebtCalculation", `${high} × 15 = ${high * 15}`);
            setText("mediumDebtCalculation", `${medium} × 8 = ${medium * 8}`);
            setText("lowDebtCalculation", `${low} × 3 = ${low * 3}`);
            setText("calculatedDebtPoints",
                critical * 25 + high * 15 + medium * 8 + low * 3
            );

            renderProjects(results);

            message.hidden = true;
            dashboard.hidden = false;

            if (results.length === 0) {
                message.hidden = false;
                message.textContent = "You have no projects yet. Create a project and submit code to start tracking technical debt.";
            }
        } catch (error) {
            message.hidden = false;
            message.className = "debt-message error";
            message.textContent = error.message || "Unable to load technical debt results.";
        } finally {
            refreshButton.disabled = false;
        }
    }

    const user = API && API.getUser ? API.getUser() : null;
    const account = document.querySelector(".dashboard-user");
    if (account && user && user.name) {
        const heading = account.querySelector("h6");
        const avatar = account.querySelector(".user-avatar");
        if (heading) heading.textContent = user.name;
        if (avatar) avatar.textContent = user.name.trim().charAt(0).toUpperCase();
    } else if (account && !user) {
        account.hidden = true;
    }

    refreshButton.addEventListener("click", loadDebt);
    loadDebt();
})();
