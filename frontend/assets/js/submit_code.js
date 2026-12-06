"use strict";

document.addEventListener("DOMContentLoaded", function () {
    const API = window.CodeLedgerAPI;

    if (!API || !API.getToken()) {
        window.location.replace("login.html");
        return;
    }

    const $ = (selector) => document.querySelector(selector);

    const projectSelect = $("#projectId");
    const projectNameInput = $("#newProjectName");
    const projectDescriptionInput = $("#newProjectDescription");
    const createProjectButton = $("#createProjectButton");
    const projectStatus = $("#projectStatus");

    const language = $("#language");
    const sourceCode = $("#sourceCode");
    const manualFileName = $("#manualFileName");
    const codeFile = $("#codeFile");
    const browseButton = $("#browseButton");
    const uploadArea = $("#uploadArea");
    const fileName = $("#fileName");
    const selectedFiles = $("#selectedFiles");

    const reviewForm = $("#codeReviewForm");
    const clearCode = $("#clearCode");
    const reviewButton = reviewForm.querySelector('[type="submit"]');

    const reviewResult = $("#reviewResult");
    const reviewResultContent = $("#reviewResultContent");
    const closeReviewResult = $("#closeReviewResult");

    closeReviewResult.addEventListener("click", () => {
        if (reviewResult.open) {
            reviewResult.close();
        }
    });

    const charCount = $("#charCount");
    const lineCount = $("#lineCount");
    const editorLanguage = $("#editorLanguage");

    let uploadedFiles = [];

    const languageExtensions = {
        python: "py",
        java: "java",
        html: "html"
    };

    const extensionLanguages = {
        py: "python",
        java: "java",
        html: "html"
    };

    function showStatus(element, message, type = "info") {
        element.className = `alert alert-${type} mt-2`;
        element.textContent = message;
    }

    function updateCounters() {
        charCount.textContent = `Characters: ${sourceCode.value.length}`;
        lineCount.textContent = `Lines: ${sourceCode.value.split("\n").length}`;
    }

    function updateLanguageLabel() {
        editorLanguage.textContent = language.value
            ? language.options[language.selectedIndex].text
            : "No language selected";
    }

    function updateManualFileName() {
        const extension = languageExtensions[language.value];

        if (!extension) {
            return;
        }

        const currentName = manualFileName.value.trim();
        const baseName = currentName
            ? currentName.replace(/\.[^.]*$/, "")
            : "my_code";

        manualFileName.value = `${baseName || "my_code"}.${extension}`;
    }

    function updateFileInput() {
        const transfer = new DataTransfer();

        uploadedFiles.forEach(file => transfer.items.add(file));
        codeFile.files = transfer.files;
    }

    function displayFiles() {
        selectedFiles.replaceChildren();

        if (uploadedFiles.length === 0) {
            fileName.textContent = "Supported formats: PY, JAVA, HTML";
            return;
        }

        fileName.textContent = `${uploadedFiles.length} file(s) selected`;

        uploadedFiles.forEach((file, index) => {
            const item = document.createElement("div");
            item.className = "selected-file-item";

            const details = document.createElement("span");
            details.textContent = `📄 ${file.name}`;

            const openButton = document.createElement("button");
            openButton.type = "button";
            openButton.textContent = "Open";
            openButton.className = "file-open-btn";

            openButton.addEventListener("click", async () => {
                try {
                    sourceCode.value = await file.text();
                    updateCounters();

                    const extension = file.name.split(".").pop().toLowerCase();
                    language.value = extensionLanguages[extension] || "";
                    updateLanguageLabel();
                } catch {
                    showStatus(
                        projectStatus,
                        `Unable to read ${file.name}.`,
                        "danger"
                    );
                }
            });

            const removeButton = document.createElement("button");
            removeButton.type = "button";
            removeButton.textContent = "Remove";
            removeButton.className = "file-remove-btn";

            removeButton.addEventListener("click", () => {
                uploadedFiles.splice(index, 1);
                updateFileInput();
                displayFiles();
            });

            item.append(details, openButton, removeButton);
            selectedFiles.appendChild(item);
        });
    }

    function addFiles(files) {
        for (const file of Array.from(files)) {
            const extension = file.name.split(".").pop().toLowerCase();

            if (!Object.hasOwn(extensionLanguages, extension)) {
                showStatus(
                    projectStatus,
                    `${file.name} is not a supported file. Use .py, .java or .html.`,
                    "warning"
                );
                continue;
            }

            if (file.size > 100000) {
                showStatus(
                    projectStatus,
                    `${file.name} exceeds the 100,000-character backend limit.`,
                    "warning"
                );
                continue;
            }

            const exists = uploadedFiles.some(
                item => item.name === file.name && item.size === file.size
            );

            if (!exists) {
                uploadedFiles.push(file);
            }
        }

        updateFileInput();
        displayFiles();

        if (uploadedFiles.length > 0 && !sourceCode.value.trim()) {
            const firstFile = uploadedFiles[0];
            const extension = firstFile.name.split(".").pop().toLowerCase();

            firstFile.text().then(content => {
                sourceCode.value = content;
                language.value = extensionLanguages[extension];
                updateCounters();
                updateLanguageLabel();
            }).catch(() => {
                showStatus(
                    projectStatus,
                    `Unable to read ${firstFile.name}.`,
                    "danger"
                );
            });
        }
    }

    async function loadProjects(selectedId = null) {
        projectSelect.replaceChildren();

        const loadingOption = document.createElement("option");
        loadingOption.value = "";
        loadingOption.textContent = "Loading projects...";
        projectSelect.appendChild(loadingOption);

        const projects = await API.request("/projects");

        projectSelect.replaceChildren();

        const placeholder = document.createElement("option");
        placeholder.value = "";
        placeholder.textContent = projects.length
            ? "Select a project"
            : "No projects yet — create one below";

        projectSelect.appendChild(placeholder);

        projects.forEach(project => {
            const option = document.createElement("option");
            option.value = project.id;
            option.textContent = project.name;

            if (selectedId !== null && String(project.id) === String(selectedId)) {
                option.selected = true;
            }

            projectSelect.appendChild(option);
        });
    }

    async function loadLatestSubmission(projectId) {
        try {
            showStatus(projectStatus, "Loading the latest saved code...");

            const submissions = await API.request(
                `/projects/${projectId}/submissions`
            );

            if (!Array.isArray(submissions) || submissions.length === 0) {
                sourceCode.value = "";
                manualFileName.value = "";
                language.value = "";
                uploadedFiles = [];
                codeFile.value = "";
                updateFileInput();
                displayFiles();
                updateCounters();
                updateLanguageLabel();

                showStatus(
                    projectStatus,
                    "This project has no saved code submissions yet.",
                    "info"
                );
                return;
            }

            const latest = submissions.slice().sort((a, b) =>
                (Date.parse(b.submittedAt) || 0) -
                (Date.parse(a.submittedAt) || 0)
            )[0];

            sourceCode.value = latest.sourceCode || "";
            language.value = (latest.language || "").toLowerCase();
            manualFileName.value = latest.fileName || "";

            uploadedFiles = [];
            codeFile.value = "";
            updateFileInput();
            displayFiles();
            updateCounters();
            updateLanguageLabel();

            showStatus(
                projectStatus,
                `Loaded the latest saved code: ${latest.fileName || "submission"}.`,
                "success"
            );
        } catch (error) {
            showStatus(
                projectStatus,
                `Could not load the project's saved code: ${error.message}`,
                "danger"
            );
        }
    }

    projectSelect.addEventListener("change", () => {
        if (projectSelect.value) {
            loadLatestSubmission(projectSelect.value);
        }
    });

    createProjectButton.addEventListener("click", async () => {
        const name = projectNameInput.value.trim();
        const description = projectDescriptionInput.value.trim();

        if (!name) {
            showStatus(projectStatus, "Enter a project name first.", "warning");
            projectNameInput.focus();
            return;
        }

        createProjectButton.disabled = true;
        createProjectButton.textContent = "Creating...";

        try {
            const project = await API.request("/projects", {
                method: "POST",
                body: JSON.stringify({ name, description })
            });

            await loadProjects(project.id);

            projectNameInput.value = "";
            projectDescriptionInput.value = "";

            showStatus(
                projectStatus,
                `Project "${project.name}" created successfully.`,
                "success"
            );
        } catch (error) {
            showStatus(projectStatus, error.message, "danger");
        } finally {
            createProjectButton.disabled = false;
            createProjectButton.textContent = "Create";
        }
    });

    function addResultHeading(text) {
        const heading = document.createElement("h5");
        heading.className = "mt-4 mb-3";
        heading.textContent = text;
        reviewResultContent.appendChild(heading);
    }

    function addResultText(label, value) {
        const paragraph = document.createElement("p");

        const strong = document.createElement("strong");
        strong.textContent = `${label}: `;

        paragraph.append(strong, document.createTextNode(value ?? "—"));
        reviewResultContent.appendChild(paragraph);
    }

    function renderReview(review, submission) {
        addResultHeading(submission.fileName);

        addResultText("Language", submission.language);
        addResultText("Quality score", `${review.qualityScore}/100`);
        addResultText("Summary", review.summary);

        const findings = Array.isArray(review.findings) ? review.findings : [];

        const count = document.createElement("p");
        count.textContent = `Findings detected: ${findings.length}`;
        reviewResultContent.appendChild(count);

        if (findings.length === 0) {
            const success = document.createElement("div");
            success.className = "alert alert-success";
            success.textContent =
                "No issues were detected by the available analysis rules.";
            reviewResultContent.appendChild(success);
            return;
        }

        const table = document.createElement("div");
        table.className = "table-responsive";

        const tableElement = document.createElement("table");
        tableElement.className = "table table-bordered table-hover";

        const thead = document.createElement("thead");
        const headerRow = document.createElement("tr");

        [
            "Severity",
            "Finding",
            "Rule",
            "Line",
            "Description",
            "Recommendation"
        ].forEach(label => {
            const th = document.createElement("th");
            th.textContent = label;
            headerRow.appendChild(th);
        });

        thead.appendChild(headerRow);

        const tbody = document.createElement("tbody");

        findings.forEach(finding => {
            const row = document.createElement("tr");

            [
                finding.severity,
                finding.title,
                finding.ruleCode,
                finding.lineNumber ?? "—",
                finding.description,
                finding.recommendation
            ].forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value ?? "—";
                row.appendChild(cell);
            });

            tbody.appendChild(row);
        });

        tableElement.append(thead, tbody);
        table.appendChild(tableElement);
        reviewResultContent.appendChild(table);
    }

    async function submitAndReview(projectId, file, code, selectedLanguage) {
        const submission = await API.request(
            `/projects/${projectId}/submissions`,
            {
                method: "POST",
                body: JSON.stringify({
                    fileName: file,
                    language: selectedLanguage,
                    sourceCode: code
                })
            }
        );

        const review = await API.request(
            `/projects/${projectId}/submissions/${submission.id}/reviews`,
            { method: "POST" }
        );

        renderReview(review, submission);
    }

    reviewForm.addEventListener("submit", async event => {
        event.preventDefault();

        const projectId = projectSelect.value;

        if (!projectId) {
            showStatus(
                projectStatus,
                "Please select a project or create one first.",
                "warning"
            );
            projectSelect.focus();
            return;
        }

        const jobs = [];

        if (uploadedFiles.length > 0) {
            for (const file of uploadedFiles) {
                const extension = file.name.split(".").pop().toLowerCase();
                const fileLanguage = extensionLanguages[extension];

                if (language.value && language.value !== fileLanguage) {
                    showStatus(
                        projectStatus,
                        `The selected language does not match ${file.name}.`,
                        "warning"
                    );
                    return;
                }

                jobs.push({
                    fileName: file.name,
                    language: fileLanguage,
                    read: () => file.text()
                });
            }
        } else {
            const selectedLanguage = language.value;
            const code = sourceCode.value;

            if (!selectedLanguage) {
                showStatus(projectStatus, "Please select a language.", "warning");
                return;
            }

            if (!code.trim()) {
                showStatus(projectStatus, "Please enter or upload source code.", "warning");
                return;
            }

            const extension = languageExtensions[selectedLanguage];
            const enteredName = manualFileName.value.trim()
                || `my_code.${extension}`;

            if (!/^[A-Za-z0-9][A-Za-z0-9._ -]*$/.test(enteredName)) {
                showStatus(
                    projectStatus,
                    "Please enter a valid filename without folder paths or special characters.",
                    "warning"
                );
                manualFileName.focus();
                return;
            }

            const submittedFileName = enteredName.includes(".")
                ? enteredName
                : `${enteredName}.${extension}`;

            if (submittedFileName.split(".").pop().toLowerCase() !== extension) {
                showStatus(
                    projectStatus,
                    `The filename must end with .${extension} for the selected language.`,
                    "warning"
                );
                manualFileName.focus();
                return;
            }

            jobs.push({
                fileName: submittedFileName,
                language: selectedLanguage,
                read: async () => code
            });
        }

        reviewButton.disabled = true;
        reviewButton.textContent = "Submitting and reviewing...";

        if (!reviewResult.open) {
            reviewResult.showModal();
        }
        reviewResultContent.replaceChildren();

        const progress = document.createElement("div");
        progress.className = "alert alert-info";
        progress.textContent = "Saving submissions and running code reviews...";
        reviewResultContent.appendChild(progress);

        let completed = 0;

        try {
            for (const job of jobs) {
                const code = await job.read();

                if (!code.trim()) {
                    throw new Error(`${job.fileName} is empty.`);
                }

                if (code.length > 100000) {
                    throw new Error(
                        `${job.fileName} exceeds the 100,000-character limit.`
                    );
                }

                await submitAndReview(
                    projectId,
                    job.fileName,
                    code,
                    job.language
                );

                completed++;
                progress.textContent =
                    `Completed ${completed} of ${jobs.length} code review(s).`;
            }

            progress.className = "alert alert-success";
            progress.textContent =
                `Successfully completed ${completed} code review(s).`;

            showStatus(
                projectStatus,
                "Your code was submitted and reviewed successfully.",
                "success"
            );
        } catch (error) {
            progress.className = "alert alert-danger";
            progress.textContent =
                `Review stopped after ${completed} successful review(s). ${error.message}`;

            showStatus(projectStatus, error.message, "danger");

            if (/unauthorized|authentication|jwt|token expired/i.test(error.message)) {
                API.clearSession();
                window.location.replace("login.html");
            }
        } finally {
            reviewButton.disabled = false;
            reviewButton.textContent = "Review My Code";
        }
    });

    browseButton.addEventListener("click", () => codeFile.click());

    codeFile.addEventListener("change", () => {
        addFiles(codeFile.files);
    });

    uploadArea.addEventListener("dragover", event => {
        event.preventDefault();
        uploadArea.classList.add("drag-over");
    });

    uploadArea.addEventListener("dragleave", () => {
        uploadArea.classList.remove("drag-over");
    });

    uploadArea.addEventListener("drop", event => {
        event.preventDefault();
        uploadArea.classList.remove("drag-over");
        addFiles(event.dataTransfer.files);
    });

    language.addEventListener("change", () => {
        updateLanguageLabel();
        updateManualFileName();
    });
    sourceCode.addEventListener("input", updateCounters);

    clearCode.addEventListener("click", () => {
        sourceCode.value = "";
        uploadedFiles = [];
        codeFile.value = "";

        updateFileInput();
        displayFiles();
        updateCounters();

        if (reviewResult.open) {
            reviewResult.close();
        }
        reviewResultContent.replaceChildren();

        showStatus(projectStatus, "Editor and selected files cleared.", "info");
    });

    updateCounters();
    updateLanguageLabel();
    displayFiles();

    const requestedProjectId =
        new URLSearchParams(window.location.search).get("projectId");

    loadProjects(requestedProjectId).then(async () => {
        if (
            requestedProjectId &&
            Array.from(projectSelect.options).some(
                option => option.value === requestedProjectId
            )
        ) {
            await loadLatestSubmission(requestedProjectId);
        }
    }).catch(error => {
        showStatus(projectStatus, error.message, "danger");
        projectSelect.replaceChildren();

        const option = document.createElement("option");
        option.value = "";
        option.textContent = "Unable to load projects";
        projectSelect.appendChild(option);
    });
});
