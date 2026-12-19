
document.addEventListener("DOMContentLoaded", function () {
    const container = document.getElementById("propertyContainer");

    if (container) {
        loadProperties();
    }

    const searchForm = document.getElementById("searchForm");

    if (searchForm) {
        searchForm.addEventListener("submit", function (event) {
            event.preventDefault();

            const location = document.getElementById("searchLocation").value.trim();

            if (location) {
                loadProperties(
                    "/api/properties/search/location?location=" +
                    encodeURIComponent(location)
                );
            } else {
                loadProperties();
            }
        });
    }
});

async function loadProperties(endpoint = "/api/properties") {
    const container = document.getElementById("propertyContainer");

    if (!container) return;

    container.innerHTML = "<p>Loading properties...</p>";

    try {
        const properties = await apiRequest(endpoint);

        container.innerHTML = "";

        if (!Array.isArray(properties) || properties.length === 0) {
            container.innerHTML = "<p>No properties found.</p>";
            return;
        }

        for (const property of properties) {
            let imageUrl = "https://placehold.co/600x400?text=No+Property+Image";

            try {
                const images = await apiRequest(
                    `/api/properties/${property.id}/images`
                );

                if (Array.isArray(images) && images.length > 0) {
                    imageUrl = API_BASE_URL + images[0].imageUrl;
                }
            } catch (error) {
                console.log("Image loading failed:", error.message);
            }

            const card = document.createElement("div");
            card.className = "property-card";

            const image = document.createElement("img");
            image.className = "property-image";
            image.src = imageUrl;
            image.alt = property.title || "Property";
            image.onerror = function () {
                this.src = "https://placehold.co/600x400?text=No+Property+Image";
            };

            const content = document.createElement("div");
            content.className = "property-content";

            const title = document.createElement("h3");
            title.textContent = property.title;

            const location = document.createElement("p");
            location.textContent = "Location: " + property.location;

            const price = document.createElement("p");
            price.textContent =
                "Price: ₹" + Number(property.price).toLocaleString("en-IN");

            const status = document.createElement("p");
            status.textContent = "Status: " + property.status;

            const button = document.createElement("a");
            button.className = "btn";
            button.textContent = "View Details";
            button.href = "property-details.html?id=" +
                encodeURIComponent(property.id);

            content.append(title, location, price, status, button);
            card.append(image, content);
            container.appendChild(card);
        }

    } catch (error) {
        container.innerHTML =
            "<p class='error-message'>Unable to load properties: " +
            escapeHTML(error.message) + "</p>";
    }
}

function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, function (character) {
        return {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        }[character];
    });
}
