// add event

const eventTypeInput = document.getElementById("eventTypeInput")
const hostedByInput = document.getElementById("hostedByInput")
const descriptionInput = document.getElementById("descriptionInput")
const addressInput = document.getElementById("addressInput")

const addButton = document.getElementById("addButton")

async function addNewEvent() {
    // Validate all fields are filled
    if (!eventTypeInput.value || !hostedByInput.value || !descriptionInput.value || !addressInput.value) {
        alert("Please fill in all required fields");
        return;
    }

    // Geocode the address
    try {
        const geocodeRes = await fetch(`/api/geocode?address=${encodeURIComponent(addressInput.value)}`);
        if (!geocodeRes.ok) {
            alert("Could not geocode address. Please enter a valid address.");
            return;
        }
        const geocodeData = await geocodeRes.json();
        if (!geocodeData.valid) {
            alert(`Address error: ${geocodeData.message}`);
            return;
        }

        // Create event with Location object
        const response = await fetch('/api/events', {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                eventType: eventTypeInput.value,
                hostedBy: hostedByInput.value,
                description: descriptionInput.value,
                location: {
                    address: geocodeData.address,
                    latitude: geocodeData.latitude,
                    longitude: geocodeData.longitude
                }
            })
        })

        if (response.status === 201) {
            const createdEvent = await response.json()
            window.location.href = `/event?id=${createdEvent.eventId}`
        } else {
            alert("Error creating event")
        }
    } catch (error) {
        alert("Error: " + error.message);
    }
}

addButton?.addEventListener("click", addNewEvent)
