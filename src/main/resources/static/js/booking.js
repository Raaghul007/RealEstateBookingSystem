
document.addEventListener("DOMContentLoaded", function () {
    const params = new URLSearchParams(window.location.search);
    const propertyId = params.get("id");

    if (propertyId && document.getElementById("propertyTitle")) {
        loadPropertyDetails(propertyId);
    }

    if (document.getElementById("bookingContainer")) {
        loadCustomerBookings();
    }
});

async function loadPropertyDetails(propertyId) {
    try {
        const property = await apiRequest(
            `/api/properties/${propertyId}`
        );

        document.getElementById("propertyTitle").textContent = property.title;
        document.getElementById("propertyLocation").textContent =
            property.location;
        document.getElementById("propertyPrice").textContent =
            "₹" + Number(property.price).toLocaleString("en-IN");
        document.getElementById("propertyDescription").textContent =
            property.description || "No description available.";
        document.getElementById("propertyType").textContent =
            property.propertyType;
        document.getElementById("propertyBedrooms").textContent =
            property.bedrooms;
        document.getElementById("propertyBathrooms").textContent =
            property.bathrooms;
        document.getElementById("propertyArea").textContent =
            property.area;
        document.getElementById("propertyStatus").textContent =
            property.status;

        const imageContainer = document.getElementById("detailsImages");
        const images = await apiRequest(
            `/api/properties/${propertyId}/images`
        );

        imageContainer.innerHTML = "";

        if (images.length > 0) {
            images.forEach(function (item) {
                const image = document.createElement("img");
                image.src = API_BASE_URL + item.imageUrl;
                image.alt = property.title;
                image.className = "details-image";
                image.onerror = function () {
                    this.src = "https://placehold.co/600x400?text=Image+Unavailable";
                };
                imageContainer.appendChild(image);
            });
        } else {
            imageContainer.textContent = "No property images available.";
        }

        const bookButton = document.getElementById("bookButton");

        if (bookButton) {
            bookButton.disabled = property.status !== "AVAILABLE";

            if (property.status !== "AVAILABLE") {
                bookButton.textContent = "Property Not Available";
            } else {
                bookButton.onclick = function () {
                    createBooking(propertyId);
                };
            }
        }

        loadPropertyReviews(propertyId);

    } catch (error) {
        alert("Unable to load property: " + error.message);
    }
}

async function createBooking(propertyId) {
    if (!requireLogin("CUSTOMER")) return;

    const customerId = localStorage.getItem("customerId");

    if (!customerId) {
        alert("Customer ID is not available. Please login again.");
        return;
    }

    if (!confirm("Do you want to book this property?")) return;

    try {
        const result = await apiRequest("/api/bookings", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                customerId: Number(customerId),
                propertyId: Number(propertyId)
            })
        });

        alert("Booking created successfully! Booking ID: " + result.id);
        window.location.href = "customer-dashboard.html";

    } catch (error) {
        alert(error.message);
    }
}

async function loadCustomerBookings() {
    if (!requireLogin("CUSTOMER")) return;

    const customerId = localStorage.getItem("customerId");
    const container = document.getElementById("bookingContainer");

    if (!customerId) {
        container.textContent =
            "Customer ID is missing. Please login again.";
        return;
    }

    try {
        const bookings = await apiRequest(
            `/api/bookings/customer/${customerId}`
        );

        container.innerHTML = "";

        if (bookings.length === 0) {
            container.textContent = "You have no bookings yet.";
            return;
        }

        bookings.forEach(function (booking) {
            const card = document.createElement("div");
            card.className = "booking-card";

            const title = document.createElement("h3");
            title.textContent = booking.propertyTitle;

            const id = document.createElement("p");
            id.textContent = "Booking ID: " + booking.id;

            const amount = document.createElement("p");
            amount.textContent =
                "Amount: ₹" +
                Number(booking.bookingAmount).toLocaleString("en-IN");

            const status = document.createElement("p");
            status.textContent = "Status: " + booking.status;

            card.append(title, id, amount, status);
            container.appendChild(card);
        });

    } catch (error) {
        container.textContent = "Unable to load bookings: " + error.message;
    }
}

async function loadPropertyReviews(propertyId) {
    const container = document.getElementById("reviewContainer");
    if (!container) return;

    try {
        const reviews = await apiRequest(
            `/api/reviews/property/${propertyId}`
        );

        container.innerHTML = "";

        if (reviews.length === 0) {
            container.textContent = "No reviews yet.";
            return;
        }

        reviews.forEach(function (review) {
            const item = document.createElement("div");
            item.className = "review-card";

            const heading = document.createElement("h4");
            heading.textContent =
                (review.customerName || "Customer") +
                " - " + review.rating + "/5";

            const comment = document.createElement("p");
            comment.textContent = review.comment || "";

            item.append(heading, comment);
            container.appendChild(item);
        });

    } catch (error) {
        container.textContent = "Unable to load reviews.";
    }
}
