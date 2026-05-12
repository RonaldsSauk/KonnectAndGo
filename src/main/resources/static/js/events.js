// add event

const eventTypeInput = document.getElementById("eventTypeInput")
const hostedByInput = document.getElementById("hostedByInput")
const descriptionInput = document.getElementById("descriptionInput")
const addressInput = document.getElementById("addressInput")
const startTimeInput = document.getElementById("startTimeInput")
const endTimeInput = document.getElementById("endTimeInput")

const addButton = document.getElementById("addButton")

function formatLocalDateTime(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day}T${hours}:${minutes}`;
}

document.addEventListener('DOMContentLoaded', function() {
    if (!startTimeInput || !endTimeInput) return;

    const now = new Date();
    const endDefault = new Date(now.getTime() + 120 * 60 * 1000);

    if (!startTimeInput.value) {
        startTimeInput.value = formatLocalDateTime(now);
    }
    if (!endTimeInput.value) {
        endTimeInput.value = formatLocalDateTime(endDefault);
    }
});

async function addNewEvent() {
    // Validate all fields are filled
    if (!eventTypeInput.value || !hostedByInput.value || !descriptionInput.value || !addressInput.value || !startTimeInput.value || !endTimeInput.value) {
        alert("Please fill in all required fields");
        return;
    }

    // Validate end time is after start time
    const startTime = new Date(startTimeInput.value);
    const endTime = new Date(endTimeInput.value);
    if (endTime <= startTime) {
        alert("Event end time must be after start time");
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
                },
                startTime: startTimeInput.value,
                endTime: endTimeInput.value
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
