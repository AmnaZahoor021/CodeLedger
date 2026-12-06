"use strict";

document.addEventListener("DOMContentLoaded", function () {

    const API = window.CodeLedgerAPI;

    // Display messages safely without inserting HTML.
    function showMessage(form, message, type) {
        let messageBox = form.querySelector(".auth-message");

        if (!messageBox) {
            messageBox = document.createElement("div");
            messageBox.className = "auth-message mb-3";
            messageBox.setAttribute("role", "alert");
            messageBox.setAttribute("aria-live", "polite");
            form.prepend(messageBox);
        }

        messageBox.className =
            `auth-message alert alert-${type} mb-3`;

        messageBox.textContent = message;
    }

    function setLoading(button, loading, originalText) {
        button.disabled = loading;
        button.textContent = loading ? "Please wait..." : originalText;
    }

    // LOGIN: Show / Hide Password
    const passwordInput = document.getElementById("password");
    const togglePassword = document.getElementById("togglePassword");

    if (togglePassword && passwordInput) {
        togglePassword.addEventListener("click", function () {
            const showing = passwordInput.type === "password";

            passwordInput.type = showing ? "text" : "password";
            togglePassword.textContent = showing ? "Hide" : "Show";
        });
    }

    // SIGNUP: Show / Hide Passwords
    document.querySelectorAll(".toggle-signup-password")
        .forEach(function (button) {

            button.addEventListener("click", function () {
                const targetId = button.dataset.target;
                const input = document.getElementById(targetId);

                if (!input) return;

                const showing = input.type === "password";

                input.type = showing ? "text" : "password";
                button.textContent = showing ? "Hide" : "Show";
            });
        });

    // LOGIN FORM
    const loginForm = document.getElementById("loginForm");

    if (loginForm) {

        const loginButton = loginForm.querySelector(
            'button[type="submit"]'
        );

        const originalText = loginButton.textContent.trim();

        const params = new URLSearchParams(window.location.search);

        if (params.get("registered") === "1") {
            showMessage(
                loginForm,
                "Registration successful! Please sign in with your new account.",
                "success"
            );
        }

        loginForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            const email = document.getElementById("email")
                .value.trim();

            const password = passwordInput.value;

            if (!email || !password) {
                showMessage(
                    loginForm,
                    "Please enter your email and password.",
                    "warning"
                );
                return;
            }

            setLoading(loginButton, true, originalText);

            try {
                const response = await API.request("/auth/login", {
                    method: "POST",
                    auth: false,
                    body: JSON.stringify({
                        email,
                        password
                    })
                });

                API.setSession(response);

                window.location.replace("dashboard.html");

            } catch (error) {
                showMessage(
                    loginForm,
                    error.message,
                    "danger"
                );

                setLoading(loginButton, false, originalText);
            }
        });
    }

    // SIGNUP FORM
    const signupForm = document.getElementById("signupForm");

    if (signupForm) {
        const signupButton = signupForm.querySelector('button[type="submit"]');
        const originalText = signupButton.textContent.trim();

        const fields = {
            name: document.getElementById("fullName"),
            email: document.getElementById("signupEmail"),
            password: document.getElementById("signupPassword"),
            confirm: document.getElementById("confirmPassword"),
            terms: document.getElementById("terms")
        };

        function clearFieldError(input) {
            if (!input) return;

            input.classList.remove("cl-invalid");
            input.removeAttribute("aria-invalid");

            const wrapper = input.closest(".mb-3") || input.parentElement;
            const error = wrapper.querySelector(".cl-field-error");

            if (error) error.remove();
        }

        function showFieldError(input, message) {
            clearFieldError(input);

            input.classList.add("cl-invalid");
            input.setAttribute("aria-invalid", "true");

            const wrapper = input.closest(".mb-3") || input.parentElement;
            const error = document.createElement("small");

            error.className = "cl-field-error";
            error.setAttribute("role", "alert");
            error.textContent = message;

            wrapper.appendChild(error);
        }

        Object.values(fields).forEach(function (input) {
            input.addEventListener("input", function () {
                clearFieldError(input);
            });

            input.addEventListener("change", function () {
                clearFieldError(input);
            });
        });

        signupForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            Object.values(fields).forEach(clearFieldError);

            const oldMessage = signupForm.querySelector(".auth-message");
            if (oldMessage) oldMessage.remove();

            const name = fields.name.value.trim();
            const email = fields.email.value.trim();
            const password = fields.password.value;
            const confirmPassword = fields.confirm.value;

            let firstInvalidField = null;

            function invalidate(input, message) {
                showFieldError(input, message);
                if (!firstInvalidField) firstInvalidField = input;
            }

            if (!name) {
                invalidate(fields.name, "Please enter your full name.");
            }

            if (!email) {
                invalidate(fields.email, "Please enter your email address.");
            } else if (!fields.email.validity.valid) {
                invalidate(fields.email, "Please enter a valid email address.");
            }

            if (!password) {
                invalidate(fields.password, "Please enter a password.");
            } else if (password.length < 8) {
                invalidate(fields.password, "Password must contain at least 8 characters.");
            }

            if (!confirmPassword) {
                invalidate(fields.confirm, "Please confirm your password.");
            } else if (password !== confirmPassword) {
                invalidate(fields.confirm, "Passwords do not match.");
            }

            if (!fields.terms.checked) {
                invalidate(fields.terms, "Please accept the Terms and Conditions.");
            }

            if (firstInvalidField) {
                showMessage(
                    signupForm,
                    "Please correct the highlighted fields before creating your account.",
                    "warning"
                );
                firstInvalidField.focus();
                return;
            }

            setLoading(signupButton, true, originalText);

            try {
                await API.request("/auth/register", {
                    method: "POST",
                    auth: false,
                    body: JSON.stringify({ name, email, password })
                });

                window.location.replace("login.html?registered=1");

            } catch (error) {
                showMessage(signupForm, error.message, "danger");
                setLoading(signupButton, false, originalText);
            }
        });
    }
});
