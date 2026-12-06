// SAMPLE BUG DETAILS
const bugDetails = [
    {
        id: 1,
        title: "SQL Injection Vulnerability",
        category: "Security Issue",
        severity: "Critical",
        status: "Open",
        date: "20 Nov 2026",
        file: "login.py",
        line: "42",
        description: "User input is directly included in an SQL query, which may allow an attacker to manipulate database commands.",
        affectedCode: `query = "SELECT * FROM users WHERE username = '" + username + "'"
cursor.execute(query)`,
        explanation: "The application directly combines user input with an SQL query. An attacker could enter specially crafted input to change the intended query and potentially access or modify unauthorized database records.",
        risk: "This vulnerability can expose sensitive user information and compromise database security.",
        suggestedFix: `query = "SELECT * FROM users WHERE username = %s"
cursor.execute(query, (username,))`
    },

    {
        id: 2,
        title: "Cross-Site Scripting (XSS)",
        category: "Security Issue",
        severity: "Critical",
        status: "In Progress",
        date: "19 Nov 2026",
        file: "comments.js",
        line: "28",
        description: "Unescaped user input can execute malicious scripts in the browser.",
        affectedCode: `element.innerHTML = userComment;`,
        explanation: "The application inserts user-provided content directly into HTML. Malicious scripts may execute when another user views the content.",
        risk: "This can expose user sessions and sensitive information.",
        suggestedFix: `element.textContent = userComment;`
    },

    {
        id: 3,
        title: "Unused Variable Detected",
        category: "Code Quality",
        severity: "High",
        status: "Open",
        date: "18 Nov 2026",
        file: "main.py",
        line: "15",
        description: "A declared variable is never used in the program.",
        affectedCode: `total = 100
unused_value = 50
print(total)`,
        explanation: "The variable unused_value is declared but never used. Unnecessary variables make code harder to maintain.",
        risk: "Unused variables can reduce code readability and indicate incomplete implementation.",
        suggestedFix: `total = 100
print(total)`
    },

    {
        id: 4,
        title: "Missing Error Handling",
        category: "Reliability",
        severity: "Medium",
        status: "Resolved",
        date: "17 Nov 2026",
        file: "data.py",
        line: "36",
        description: "An exception is not handled properly when reading a file.",
        affectedCode: `file = open("data.txt", "r")
data = file.read()`,
        explanation: "The program attempts to read a file without handling possible errors such as a missing file or permission problems.",
        risk: "The application may crash unexpectedly.",
        suggestedFix: `try:
    with open("data.txt", "r") as file:
        data = file.read()
except FileNotFoundError:
    print("File not found")`
    },

    {
        id: 5,
        title: "Inefficient Loop",
        category: "Performance",
        severity: "Low",
        status: "Open",
        date: "16 Nov 2026",
        file: "process.py",
        line: "22",
        description: "A loop performs unnecessary repeated operations.",
        affectedCode: `for item in items:
    print(len(items))`,
        explanation: "The length of the list is calculated repeatedly even though it does not change during the loop.",
        risk: "Unnecessary repeated operations can affect performance.",
        suggestedFix: `total_items = len(items)

for item in items:
    print(total_items)`
    },

    {
        id: 6,
        title: "Hardcoded Password",
        category: "Security",
        severity: "High",
        status: "Resolved",
        date: "15 Nov 2026",
        file: "database.py",
        line: "10",
        description: "A password is stored directly inside the source code.",
        affectedCode: `password = "admin123"`,
        explanation: "Storing passwords directly in source code can expose credentials when the code is shared or uploaded.",
        risk: "Unauthorized users may gain access to protected systems.",
        suggestedFix: `import os

password = os.environ.get("DB_PASSWORD")`
    }
];


// GET BUG ID FROM URL
const urlParams = new URLSearchParams(window.location.search);
const bugId = Number(urlParams.get("id"));

const bug = bugDetails.find(function(item) {
    return item.id === bugId;
});


// DISPLAY BUG DETAILS
function displayBugDetails() {

    if (!bug) {
        document.getElementById("detailBugTitle").textContent =
            "Bug Not Found";

        document.getElementById("detailBugCategory").textContent =
            "The requested bug does not exist.";

        document.getElementById("detailDescription").textContent =
            "Please return to Bug Reports and select a valid bug.";

        return;
    }

    document.getElementById("detailBugTitle").textContent = bug.title;
    document.getElementById("detailBugCategory").textContent =
        bug.category + " · Bug #" + String(bug.id).padStart(3, "0");

    document.getElementById("detailSeverity").textContent = bug.severity;
    document.getElementById("detailSeverity").className =
        "severity-badge severity-" + bug.severity.toLowerCase();

    document.getElementById("detailStatus").textContent = bug.status;

    let statusClass = "status-open";

    if (bug.status === "In Progress") {
        statusClass = "status-progress";
    }

    if (bug.status === "Resolved") {
        statusClass = "status-resolved";
    }

    document.getElementById("detailStatus").className =
        "status-badge " + statusClass;

    document.getElementById("detailDescription").textContent =
        bug.description;

    document.getElementById("detailFile").textContent = bug.file;
    document.getElementById("detailLine").textContent = bug.line;
    document.getElementById("detailDate").textContent = bug.date;

    document.getElementById("affectedCode").textContent =
        bug.affectedCode;

    document.getElementById("aiExplanation").textContent =
        bug.explanation;

    document.querySelector(".risk-note span").textContent =
        bug.risk;

    document.getElementById("suggestedFix").textContent =
        bug.suggestedFix;
}


// COPY SUGGESTED CODE
const copyButton = document.getElementById("copyFixBtn");

copyButton.addEventListener("click", function() {

    const code = document.getElementById("suggestedFix").textContent;

    navigator.clipboard.writeText(code).then(function() {
        copyButton.textContent = "Copied!";

        setTimeout(function() {
            copyButton.textContent = "Copy Suggested Code";
        }, 2000);

    }).catch(function() {
        copyButton.textContent = "Copy Failed";
    });

});


// INITIALIZE PAGE
displayBugDetails();
