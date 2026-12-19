
document.addEventListener("DOMContentLoaded", function () {

    // Customer registration
    const registerForm = document.getElementById("registerForm");

    if (registerForm) {
        registerForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            const customer = {
                fullName: document.getElementById("fullName").value.trim(),
                email: document.getElementById("email").value.trim(),
                password: document.getElementById("password").value,
                phone: document.getElementById("phone").value.trim(),
                address: document.getElementById("address").value.trim()
            };

            try {
                await apiRequest("/api/customers/register", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(customer)
                });

                alert("Registration successful! Please login.");
                window.location.href = "login.html";

            } catch (error) {
                alert(error.message);
            }
        });
    }

    // Customer login
    const loginForm = document.getElementById("loginForm");

    if (loginForm) {
        loginForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            const loginData = {
                email: document.getElementById("email").value.trim(),
                password: document.getElementById("password").value
            };

            try {
                const result = await apiRequest("/api/customers/login", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(loginData)
                });

                saveLogin(result);

                if (result.role !== "CUSTOMER") {
                    throw new Error("Customer login returned an unexpected role.");
                }

                window.location.href = "customer-dashboard.html";

            } catch (error) {
                alert(error.message);
            }
        });
    }

    // Admin login
    const adminLoginForm = document.getElementById("adminLoginForm");

    if (adminLoginForm) {
        adminLoginForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            const loginData = {
                email: document.getElementById("email").value.trim(),
                password: document.getElementById("password").value
            };

            try {
                const result = await apiRequest("/api/admin/login", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(loginData)
                });

                saveLogin(result);

                if (result.role !== "ADMIN") {
                    throw new Error("Admin login returned an unexpected role.");
                }

                window.location.href = "admin-dashboard.html";

            } catch (error) {
                alert(error.message);
            }
        });
    }

});
