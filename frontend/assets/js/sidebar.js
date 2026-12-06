"use strict";

document.addEventListener("DOMContentLoaded", function () {
    const sidebar = document.querySelector(".dashboard-sidebar");
    const logo = sidebar?.querySelector(".sidebar-logo");

    if (!sidebar || !logo) return;

    // Remove the old topbar hamburger and backdrop, if present.
    document.querySelectorAll(".sidebar-toggle, .sidebar-overlay").forEach(
        element => element.remove()
    );

    const toggle = document.createElement("button");
    toggle.type = "button";
    toggle.className = "sidebar-collapse-toggle";
    toggle.textContent = "<<";
    toggle.setAttribute("aria-label", "Collapse sidebar");
    toggle.setAttribute("aria-expanded", "true");

    logo.appendChild(toggle);

    function updateButton() {
        const collapsed = document.body.classList.contains("sidebar-collapsed");

        toggle.textContent = collapsed ? ">>" : "<<";
        toggle.setAttribute("aria-expanded", String(!collapsed));
        toggle.setAttribute(
            "aria-label",
            collapsed ? "Expand sidebar" : "Collapse sidebar"
        );
    }

    toggle.addEventListener("click", function () {
        document.body.classList.toggle("sidebar-collapsed");
        updateButton();
    });

    updateButton();
});
