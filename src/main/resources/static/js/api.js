
const API_BASE_URL = "http://localhost:8080";

function getToken() {
    return localStorage.getItem("token");
}

function getUserRole() {
    return localStorage.getItem("role");
}

function getUserEmail() {
    return localStorage.getItem("email");
}

async function apiRequest(endpoint, options = {}) {
    const headers = {
        ...(options.headers || {})
    };

    const token = getToken();

    if (token) {
        headers.Authorization = "Bearer " + token;
    }

    const response = await fetch(API_BASE_URL + endpoint, {
        ...options,
        headers
    });

    const contentType = response.headers.get("content-type") || "";

    let data = null;

    if (contentType.includes("application/json")) {
        data = await response.json();
    } else {
        data = await response.text();
    }

    if (!response.ok) {
        const message =
            (data && data.message) ||
            (data && data.error) ||
            (typeof data === "string" && data) ||
            "Request failed: " + response.status;

        throw new Error(message);
    }

    return data;
}

function saveLogin(data) {
    localStorage.setItem("token", data.token);
    localStorage.setItem("email", data.email);
    localStorage.setItem("role", data.role);
}

function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("email");
    localStorage.removeItem("role");

    window.location.href = "login.html";
}

function requireLogin(role) {
    if (!getToken()) {
        window.location.href =
            role === "ADMIN" ? "admin-login.html" : "login.html";
        return false;
    }

    if (role && getUserRole() !== role) {
        alert("You are not authorized to access this page.");
        window.location.href = "index.html";
        return false;
    }

    return true;
}
