(function () {
    "use strict";

    const API_BASE_URL = "http://localhost:8080/api";

    const TOKEN_KEY = "codeledger_access_token";
    const USER_KEY = "codeledger_user";

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function getUser() {
        const storedUser = localStorage.getItem(USER_KEY);

        if (!storedUser) {
            return null;
        }

        try {
            return JSON.parse(storedUser);
        } catch {
            return null;
        }
    }

    function setSession(authResponse) {
        if (!authResponse || !authResponse.accessToken) {
            throw new Error("The server did not return an access token.");
        }

        localStorage.setItem(TOKEN_KEY, authResponse.accessToken);

        localStorage.setItem(USER_KEY, JSON.stringify({
            userId: authResponse.userId,
            name: authResponse.name,
            email: authResponse.email
        }));
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    async function request(path, options = {}) {
        const headers = {
            "Accept": "application/json",
            ...options.headers
        };

        if (options.body) {
            headers["Content-Type"] = "application/json";
        }

        const token = getToken();

        if (token && options.auth !== false) {
            headers["Authorization"] = `Bearer ${token}`;
        }

        let response;

        try {
            response = await fetch(`${API_BASE_URL}${path}`, {
                ...options,
                headers
            });
        } catch {
            throw new Error(
                "Unable to connect to CodeLedger. Make sure the Spring Boot backend is running."
            );
        }

        const responseText = await response.text();

        let data = {};

        if (responseText) {
            try {
                data = JSON.parse(responseText);
            } catch {
                data = { message: responseText };
            }
        }

        if (!response.ok) {
            const errorMessage =
                data.detail ||
                data.message ||
                data.error ||
                `Request failed (${response.status}).`;

            throw new Error(errorMessage);
        }

        return data;
    }

    window.CodeLedgerAPI = {
        request,
        getToken,
        getUser,
        setSession,
        clearSession
    };
})();
