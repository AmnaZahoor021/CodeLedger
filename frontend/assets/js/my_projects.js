"use strict";

document.addEventListener("DOMContentLoaded", () => {
    const API = window.CodeLedgerAPI;

    if (!API || !API.getToken()) {
        window.location.replace("login.html");
        return;
    }

    const grid = document.getElementById("projectGrid");
    const count = document.getElementById("projectCount");
    const status = document.getElementById("projectStatus");
    const empty = document.getElementById("emptyProjects");
    const search = document.getElementById("projectSearch");

    const dialog = document.getElementById("editProjectDialog");
    const editForm = document.getElementById("editProjectForm");
    const editName = document.getElementById("editProjectName");
    const editDescription = document.getElementById("editProjectDescription");
    const editError = document.getElementById("editProjectError");
    const saveButton = document.getElementById("saveProject");

    let projects = [];
    let editingProjectId = null;

    function showStatus(message, type = "info") {
        status.textContent = message;
        status.dataset.type = type;
        status.hidden = !message;
    }

    function formatDate(value) {
        if (!value) return "Date unavailable";

        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return "Date unavailable";

        return date.toLocaleDateString(undefined, {
            year: "numeric",
            month: "short",
            day: "numeric"
        });
    }

    function makeButton(label, className, handler) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = className;
        button.textContent = label;
        button.addEventListener("click", handler);
        return button;
    }

    function createProjectCard(project, projectNumber) {
        const card = document.createElement("article");
        card.className = "project-card";

        const header = document.createElement("div");
        header.className = "project-card-header";

        const icon = document.createElement("div");
        icon.className = "project-card-icon";
        icon.textContent = "CL";

        const titleArea = document.createElement("div");
        titleArea.className = "project-title-area";

        const title = document.createElement("h4");
        title.textContent = project.name || "Untitled Project";
        title.style.cursor = "pointer";
        title.tabIndex = 0;
        title.setAttribute("role", "link");
        title.setAttribute("aria-label", `Open ${project.name || "project"} and load its latest code`);

        const openProject = () => {
            window.location.href =
                `submit_code.html?projectId=${encodeURIComponent(project.id)}`;
        };

        title.addEventListener("click", openProject);
        title.addEventListener("keydown", event => {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                openProject();
            }
        });

        const id = document.createElement("span");
        id.className = "project-id";
        id.textContent = `PROJECT #${projectNumber}`;

        titleArea.append(title, id);
        header.append(icon, titleArea);

        const description = document.createElement("p");
        description.className = "project-description";
        description.textContent = project.description || "No description provided.";

        const divider = document.createElement("div");
        divider.className = "project-card-divider";

        const dateRow = document.createElement("div");
        dateRow.className = "project-date-row";

        const dateLabel = document.createElement("span");
        dateLabel.textContent = "Created";

        const dateValue = document.createElement("strong");
        dateValue.textContent = formatDate(project.createdAt);

        dateRow.append(dateLabel, dateValue);

        const actions = document.createElement("div");
        actions.className = "project-card-actions";

        actions.append(
            makeButton("Edit Project", "project-button secondary", () => openEdit(project)),
            makeButton("Delete", "project-button danger", () => deleteProject(project))
        );

        card.append(header, description, divider, dateRow, actions);
        return card;
    }

    function renderProjects() {
        const query = search.value.trim().toLowerCase();

        const filtered = projects.filter(project =>
            (project.name || "").toLowerCase().includes(query) ||
            (project.description || "").toLowerCase().includes(query)
        );

        grid.replaceChildren();

        filtered.forEach(project => {
            const projectNumber = projects.indexOf(project) + 1;
            grid.appendChild(createProjectCard(project, projectNumber));
        });

        count.textContent = `${projects.length} project${projects.length === 1 ? "" : "s"} in your workspace`;

        empty.hidden = projects.length !== 0;
        grid.hidden = filtered.length === 0;

        if (projects.length > 0 && filtered.length === 0) {
            const noMatch = document.createElement("p");
            noMatch.className = "project-no-match";
            noMatch.textContent = "No projects match your search.";
            grid.appendChild(noMatch);
            grid.hidden = false;
        }
    }

    async function loadProjects() {
        grid.replaceChildren();

        const loading = document.createElement("p");
        loading.className = "project-loading";
        loading.textContent = "Loading your projects...";
        grid.appendChild(loading);

        try {
            const result = await API.request("/projects");
            projects = Array.isArray(result) ? result : [];
            renderProjects();
            showStatus("");
        } catch (error) {
            grid.replaceChildren();
            count.textContent = "Projects could not be loaded";
            showStatus(error.message, "error");
        }
    }

    function openEdit(project) {
        editingProjectId = project.id;
        editName.value = project.name || "";
        editDescription.value = project.description || "";
        editError.textContent = "";
        dialog.showModal();
        editName.focus();
    }

    function closeDialog() {
        dialog.close();
        editingProjectId = null;
        editForm.reset();
        editError.textContent = "";
    }

    document.getElementById("closeEditDialog").addEventListener("click", closeDialog);
    document.getElementById("cancelEdit").addEventListener("click", closeDialog);

    dialog.addEventListener("click", event => {
        if (event.target === dialog) closeDialog();
    });

    editForm.addEventListener("submit", async event => {
        event.preventDefault();

        const name = editName.value.trim();
        const description = editDescription.value.trim();

        if (!name) {
            editError.textContent = "Project name is required.";
            editName.focus();
            return;
        }

        if (name.length > 255 || description.length > 1000) {
            editError.textContent = "Please check the maximum field lengths.";
            return;
        }

        saveButton.disabled = true;
        saveButton.textContent = "Saving...";

        try {
            await API.request(`/projects/${editingProjectId}`, {
                method: "PUT",
                body: JSON.stringify({ name, description })
            });

            closeDialog();
            await loadProjects();
            showStatus("Project updated successfully.", "success");
        } catch (error) {
            editError.textContent = error.message;
        } finally {
            saveButton.disabled = false;
            saveButton.textContent = "Save Changes";
        }
    });

    async function deleteProject(project) {
        const confirmed = window.confirm(
            `Permanently delete "${project.name}"?\n\n` +
            "This will also permanently delete all submissions, code reviews, " +
            "and associated bug findings belonging to this project.\n\n" +
            "This action cannot be undone."
        );

        if (!confirmed) return;

        showStatus(`Deleting "${project.name}"...`);

        try {
            await API.request(`/projects/${project.id}`, {
                method: "DELETE"
            });

            projects = projects.filter(item => item.id !== project.id);
            renderProjects();
            showStatus("Project and its associated records were deleted.", "success");
        } catch (error) {
            showStatus(error.message, "error");
        }
    }

    search.addEventListener("input", renderProjects);

    loadProjects();
});
