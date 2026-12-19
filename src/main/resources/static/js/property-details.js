
const params = new URLSearchParams(window.location.search);
const propertyId = params.get("id");

async function loadPropertyDetails() {

    const loading = document.getElementById("loading");
    const details = document.getElementById("propertyDetails");

    if (!propertyId || !/^\d+$/.test(propertyId)) {
        loading.textContent = "Invalid property ID.";
        return;
    }

    try {
        const property = await apiRequest(
            `/api/properties/${propertyId}`
        );

        document.getElementById("propertyTitle").textContent =
            property.title;

        document.getElementById("propertyPrice").textContent =
            "₹ " + Number(property.price).toLocaleString("en-IN");

        document.getElementById("propertyLocation").textContent =
            property.location;

        document.getElementById("propertyType").textContent =
            property.propertyType;

        document.getElementById("bedrooms").textContent =
            property.bedrooms;

        document.getElementById("bathrooms").textContent =
            property.bathrooms;

        document.getElementById("area").textContent =
            property.area;

        document.getElementById("propertyStatus").textContent =
            property.status;

        document.getElementById("propertyDescription").textContent =
            property.description || "No description available.";

        const image = document.getElementById("propertyImage");

        image.onerror = function () {
            this.src = "https://placehold.co/1000x500?text=No+Image";
        };

        try {
            const images = await apiRequest(
                `/api/properties/${propertyId}/images`
            );

            if (images && images.length > 0) {
                image.src = API_BASE_URL + images[0].imageUrl;
            }
        } catch (error) {
            console.log("Unable to load property image:", error);
        }

        const bookButton = document.getElementById("bookButton");

        if (property.status !== "AVAILABLE") {
            bookButton.disabled = true;
            bookButton.textContent = "Property Not Available";
        }

        loading.style.display = "none";
        details.style.display = "block";

    } catch (error) {
        loading.textContent =
            "Unable to load property details. Please try again.";
        console.error(error);
    }
}

function bookProperty() {
    if (!sessionStorage.getItem("token")) {
        window.location.href = "login.html";
        return;
    }

    window.location.href =
        "customer-dashboard.html?propertyId=" + propertyId;
}

document.addEventListener("DOMContentLoaded", loadPropertyDetails);
