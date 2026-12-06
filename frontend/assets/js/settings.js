"use strict";

document.addEventListener("DOMContentLoaded", function () {
    const API = window.CodeLedgerAPI;

    if (!API || !API.getToken()) {
        window.location.replace("login.html");
        return;
    }

    const messageBox = document.getElementById("settingsMessage");
    const profileForm = document.getElementById("profileForm");
    const passwordForm = document.getElementById("passwordForm");
    const notificationsForm = document.getElementById("notificationsForm");
    const fullNameInput = document.getElementById("settingsFullName");
    const emailInput = document.getElementById("settingsEmail");
    const avatar = document.getElementById("settingsAvatar");
    const header = document.querySelector(".dashboard-user h6");

    function showMessage(message, type) {
        messageBox.textContent = message;
        messageBox.className = `settings-message show ${type}`;
    }

    function setBusy(button, busy, busyText, normalText) {
        button.disabled = busy;
        button.textContent = busy ? busyText : normalText;
    }

    function updateDisplayedName(name) {
        const cleanName = name.trim();
        if (header) header.textContent = cleanName;
        if (avatar) avatar.textContent = cleanName.charAt(0).toUpperCase() || "U";

        const storedUser = API.getUser();
        if (storedUser) {
            storedUser.name = cleanName;
            sessionStorage.setItem("codeledger_user", JSON.stringify(storedUser));
        }
    }

    async function loadSettings() {
        const settings = await API.request("/settings");
        fullNameInput.value = settings.name || "";
        emailInput.value = settings.email || "";
        document.getElementById("emailNotifications").checked = Boolean(settings.emailNotifications);
        document.getElementById("reviewNotifications").checked = Boolean(settings.reviewNotifications);
        document.getElementById("weeklySummaryNotifications").checked = Boolean(settings.weeklySummaryNotifications);
        updateDisplayedName(settings.name || "User");
    }

    profileForm.addEventListener("submit", async function (event) {
        event.preventDefault();
        const name = fullNameInput.value.trim();
        const button = document.getElementById("saveProfile");

        if (!name || name.length > 100) {
            showMessage("Enter a name between 1 and 100 characters.", "error");
            fullNameInput.focus();
            return;
        }

        setBusy(button, true, "Saving...", "Save Profile");
        try {
            const result = await API.request("/settings/profile", {
                method: "PUT",
                body: JSON.stringify({ name })
            });
            const savedName = result.name || name;
            fullNameInput.value = savedName;
            updateDisplayedName(savedName);
            showMessage("Your profile has been updated successfully.", "success");
        } catch (error) {
            showMessage(error.message || "Unable to update your profile.", "error");
        } finally {
            setBusy(button, false, "Saving...", "Save Profile");
        }
    });

    passwordForm.addEventListener("submit", async function (event) {
        event.preventDefault();
        const currentPassword = document.getElementById("currentPassword").value;
        const newPassword = document.getElementById("newPassword").value;
        const confirmPassword = document.getElementById("confirmPassword").value;
        const button = document.getElementById("savePassword");

        if (!currentPassword || !newPassword || !confirmPassword) {
            showMessage("Please complete all password fields.", "error");
            return;
        }
        if (newPassword !== confirmPassword) {
            showMessage("The new password and confirmation do not match.", "error");
            document.getElementById("confirmPassword").focus();
            return;
        }
        const passwordBytes = new TextEncoder().encode(newPassword).length;
        if (newPassword.length < 8 || passwordBytes > 72 ||
            !/[a-z]/.test(newPassword) || !/[A-Z]/.test(newPassword) ||
            !/\d/.test(newPassword) || !/[^A-Za-z0-9]/.test(newPassword)) {
            showMessage("Use at least 8 characters, no more than 72 UTF-8 bytes, and include uppercase and lowercase letters, a number, and a special character.", "error");
            return;
        }

        setBusy(button, true, "Updating...", "Update Password");
        try {
            await API.request("/settings/password", {
                method: "PUT",
                body: JSON.stringify({ currentPassword, newPassword })
            });
            passwordForm.reset();
            showMessage("Your password has been changed successfully.", "success");
        } catch (error) {
            showMessage(error.message || "Unable to change your password.", "error");
        } finally {
            setBusy(button, false, "Updating...", "Update Password");
        }
    });

    notificationsForm.addEventListener("submit", async function (event) {
        event.preventDefault();
        const button = document.getElementById("saveNotifications");
        const preferences = {
            emailNotifications: document.getElementById("emailNotifications").checked,
            reviewNotifications: document.getElementById("reviewNotifications").checked,
            weeklySummaryNotifications: document.getElementById("weeklySummaryNotifications").checked
        };

        setBusy(button, true, "Saving...", "Save Preferences");
        try {
            await API.request("/settings/notifications", {
                method: "PUT",
                body: JSON.stringify(preferences)
            });
            showMessage("Your notification preferences have been saved.", "success");
        } catch (error) {
            showMessage(error.message || "Unable to save notification preferences.", "error");
        } finally {
            setBusy(button, false, "Saving...", "Save Preferences");
        }
    });

    document.getElementById("logoutButton").addEventListener("click", function (event) {
        event.preventDefault();
        API.clearSession();
        window.location.replace("login.html");
    });

    loadSettings().catch(function (error) {
        showMessage(error.message || "Unable to load your account settings.", "error");
        if (/unauthorized|expired|token/i.test(error.message || "")) {
            API.clearSession();
            window.location.replace("login.html");
        }
    });
});
