// SAMPLE BUG DATA
const bugs = [
    {
        id: 1,
        title: "SQL Injection Vulnerability",
        category: "Security",
        severity: "Critical",
        status: "Open",
        date: "2026-11-20",
        description: "User input is directly included in an SQL query."
    },
    {
        id: 2,
        title: "Cross-Site Scripting (XSS)",
        category: "Security",
        severity: "Critical",
        status: "In Progress",
        date: "2026-11-19",
        description: "Unescaped user input can execute malicious scripts."
    },
    {
        id: 3,
        title: "Unused Variable Detected",
        category: "Code Quality",
        severity: "High",
        status: "Open",
        date: "2026-11-18",
        description: "A declared variable is never used."
    },
    {
        id: 4,
        title: "Missing Error Handling",
        category: "Reliability",
        severity: "Medium",
        status: "Resolved",
        date: "2026-11-17",
        description: "An exception is not handled properly."
    },
    {
        id: 5,
        title: "Inefficient Loop",
        category: "Performance",
        severity: "Low",
        status: "Open",
        date: "2026-11-16",
        description: "A loop performs unnecessary repeated operations."
    },
    {
        id: 6,
        title: "Hardcoded Password",
        category: "Security",
        severity: "High",
        status: "Resolved",
        date: "2026-11-15",
        description: "A password is stored directly inside the source code."
    }
];


// HTML ELEMENTS
const tableBody = document.getElementById("bugTableBody");
const searchInput = document.getElementById("bugSearch");
const severityFilter = document.getElementById("severityFilter");
const statusFilter = document.getElementById("statusFilter");
const emptyMessage = document.getElementById("emptyBugMessage");
const resultsCount = document.getElementById("resultsCount");


// DISPLAY BUGS
function displayBugs() {
    const searchValue = searchInput.value.toLowerCase();
    const selectedSeverity = severityFilter.value;
    const selectedStatus = statusFilter.value;

    const filteredBugs = bugs.filter(function(bug) {
        const matchesSearch =
            bug.title.toLowerCase().includes(searchValue) ||
            bug.category.toLowerCase().includes(searchValue);

        const matchesSeverity =
            selectedSeverity === "all" ||
            bug.severity === selectedSeverity;

        const matchesStatus =
            selectedStatus === "all" ||
            bug.status === selectedStatus;

        return matchesSearch && matchesSeverity && matchesStatus;
    });

    tableBody.innerHTML = "";

    filteredBugs.forEach(function(bug) {
        const severityClass = "severity-" + bug.severity.toLowerCase();

        let statusClass = "status-open";

        if (bug.status === "In Progress") {
            statusClass = "status-progress";
        }

        if (bug.status === "Resolved") {
            statusClass = "status-resolved";
        }

        const row = document.createElement("tr");

        row.innerHTML = `
            <td><span class="bug-title">${bug.title}</span></td>
            <td><span class="bug-category">${bug.category}</span></td>
            <td>
                <span class="severity-badge ${severityClass}">
                    ${bug.severity}
                </span>
            </td>
            <td>
                <span class="status-badge ${statusClass}">
                    ${bug.status}
                </span>
            </td>
            <td>${bug.date}</td>
            <td>
                <a href="bug_details_preview.html?id=${bug.id}"
                   class="view-bug-btn">
                    View Details →
                </a>
            </td>
        `;

        tableBody.appendChild(row);
    });

    emptyMessage.hidden = filteredBugs.length !== 0;

    resultsCount.textContent =
        "Showing " + filteredBugs.length + " of " + bugs.length + " reports";
}


// UPDATE SUMMARY CARDS
function updateBugSummary() {
    document.getElementById("totalReports").textContent = bugs.length;

    document.getElementById("criticalReports").textContent =
        bugs.filter(bug => bug.severity === "Critical").length;

    document.getElementById("openReports").textContent =
        bugs.filter(bug => bug.status === "Open").length;

    document.getElementById("resolvedReports").textContent =
        bugs.filter(bug => bug.status === "Resolved").length;
}


// EVENT LISTENERS
searchInput.addEventListener("input", displayBugs);

severityFilter.addEventListener("change", displayBugs);

statusFilter.addEventListener("change", displayBugs);


// INITIALIZE PAGE
updateBugSummary();
displayBugs();
