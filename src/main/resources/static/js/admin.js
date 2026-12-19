
document.addEventListener("DOMContentLoaded", function () {
    if (!document.getElementById("adminDashboard")) return;

    if (!requireLogin("ADMIN")) return;

    loadAdminDashboard();
    loadAdminProperties();

    const propertyForm = document.getElementById("propertyForm");

    if (propertyForm) {
        propertyForm.addEventListener("submit", addProperty);
    }

    const uploadForm = document.getElementById("imageUploadForm");

    if (uploadForm) {
        uploadForm.addEventListener("submit", uploadPropertyImage);
    }
});

async function loadAdminDashboard() {
    try {
        const data = await apiRequest("/api/admin/dashboard");

        document.getElementById("totalCustomers").textContent =
            data.totalCustomers;
        document.getElementById("totalProperties").textContent =
            data.totalProperties;
        document.getElementById("availableProperties").textContent =
            data.availableProperties;
        document.getElementById("bookedProperties").textContent =
            data.bookedProperties;
        document.getElementById("totalBookings").textContent =
            data.totalBookings;
        document.getElementById("pendingBookings").textContent =
            data.pendingBookings;
        document.getElementById("confirmedBookings").textContent =
            data.confirmedBookings;
        document.getElementById("totalPayments").textContent =
            data.totalPayments;
        document.getElementById("successfulPayments").textContent =
            data.successfulPayments;
        document.getElementById("totalRevenue").textContent =
            "₹" + Number(data.totalRevenue || 0).toLocaleString("en-IN");

    } catch (error) {
        alert("Unable to load admin dashboard: " + error.message);
    }
}

async function loadAdminProperties() {
    const container = document.getElementById("adminPropertyList");
    if (!container) return;

    try {
        const properties = await apiRequest("/api/properties");

        container.innerHTML = "";

        properties.forEach(function (property) {
            const row = document.createElement("div");
            row.className = "admin-property-row";

            const details = document.createElement("span");
            details.textContent =
                property.id + " - " + property.title +
                " | " + property.status;

            const removeButton = document.createElement("button");
            removeButton.className = "btn btn-danger";
            removeButton.textContent = "Delete";

            removeButton.onclick = function () {
                deleteProperty(property.id);
            };

            row.append(details, removeButton);
            container.appendChild(row);
        });

        if (properties.length === 0) {
            container.textContent = "No properties available.";
        }

    } catch (error) {
        container.textContent =
            "Unable to load properties: " + error.message;
    }
}

async function addProperty(event) {
    event.preventDefault();

    const property = {
        title: document.getElementById("title").value.trim(),
        propertyType: document.getElementById("propertyType").value,
        price: Number(document.getElementById("price").value),
        location: document.getElementById("location").value.trim(),
        description: document.getElementById("description").value.trim(),
        bedrooms: Number(document.getElementById("bedrooms").value),
        bathrooms: Number(document.getElementById("bathrooms").value),
        area: Number(document.getElementById("area").value)
    };

    try {
        await apiRequest("/api/properties", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(property)
        });

        alert("Property added successfully!");
        event.target.reset();

        loadAdminDashboard();
        loadAdminProperties();

    } catch (error) {
        alert("Unable to add property: " + error.message);
    }
}

async function uploadPropertyImage(event) {
    event.preventDefault();

    const propertyId =
        document.getElementById("imagePropertyId").value;

    const file =
        document.getElementById("propertyImageFile").files[0];

    if (!propertyId || !file) {
        alert("Enter a property ID and choose an image.");
        return;
    }

    const allowedTypes = ["image/jpeg", "image/png", "image/webp"];

    if (!allowedTypes.includes(file.type)) {
        alert("Choose a JPG, PNG or WEBP image.");
        return;
    }

    if (file.size > 5 * 1024 * 1024) {
        alert("Image size must not exceed 5 MB.");
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
        const result = await apiRequest(
            `/api/properties/${propertyId}/images`,
            {
                method: "POST",
                body: formData
            }
        );

        alert("Image uploaded successfully!");
        event.target.reset();

        console.log("Uploaded image:", result);

    } catch (error) {
        alert("Image upload failed: " + error.message);
    }
}

async function deleteProperty(propertyId) {
    if (!confirm("Are you sure you want to delete this property?")) {
        return;
    }

    try {
        await apiRequest(`/api/properties/${propertyId}`, {
            method: "DELETE"
        });

        alert("Property deleted successfully!");

        loadAdminDashboard();
        loadAdminProperties();

    } catch (error) {
        alert("Unable to delete property: " + error.message);
    }
}
