
async function loadMyBookings() {

    const container = document.getElementById("bookingContainer");
    const token = sessionStorage.getItem("token");

    if (!token) {
        window.location.href = "login.html";
        return;
    }

    try {

        const customerId = sessionStorage.getItem("customerId");

        if (!customerId) {
            container.textContent =
                "Customer ID is missing. Please log in again.";
            return;
        }

        const bookings = await apiRequest(
            `/api/bookings/customer/${customerId}`,
            {
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        container.innerHTML = "";

        if (!bookings || bookings.length === 0) {
            container.textContent = "You have no bookings yet.";
            return;
        }

        bookings.forEach(booking => {

            const card = document.createElement("div");
            card.className = "booking-card";

            card.innerHTML = `
                <h3>${booking.propertyTitle}</h3>
                <p><strong>Booking ID:</strong> ${booking.id}</p>
                <p><strong>Location:</strong> ${booking.propertyLocation || "Not available"}</p>
                <p><strong>Amount:</strong> ₹${Number(booking.bookingAmount).toLocaleString("en-IN")}</p>
                <p><strong>Status:</strong>
                    <span class="status">${booking.status}</span>
                </p>
                <p><strong>Booking Date:</strong> ${booking.bookingDate}</p>
            `;

            container.appendChild(card);
        });

    } catch (error) {
        console.error(error);
        container.textContent =
            "Unable to load bookings. Please try again.";
    }
}

document.addEventListener("DOMContentLoaded", loadMyBookings);
