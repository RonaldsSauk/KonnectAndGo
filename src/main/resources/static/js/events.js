// add event

const eventTypeInput = document.getElementById("eventTypeInput")
const hostedByInput = document.getElementById("hostedByInput")
const descriptionInput = document.getElementById("descriptionInput")
const addressInput = document.getElementById("addressInput")

const addButton = document.getElementById("addButton")

async function addNewEvent() {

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
            address: addressInput.value
        })
    })

    if (response.status === 201) {
        const createdEvent = await response.json()

        window.location.href = `/event?id=${createdEvent.eventId}`
    } else {
        alert("Error creating event")
    }
}

addButton?.addEventListener("click", addNewEvent)
