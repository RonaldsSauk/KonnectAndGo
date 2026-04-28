// Update event

const eventTypeInput = document.getElementById("eventTypeInput")
const hostedByInput = document.getElementById("hostedByInput")
const descriptionInput = document.getElementById("descriptionInput")
const addressInput = document.getElementById("addressInput")

const idHiddenInput = document.getElementById("idHiddenInput")
const updateButton = document.getElementById("updateButton")

async function updateEvent() {

    const response = await fetch(`/api/events/${idHiddenInput.value}`, {
        method: "PATCH",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            eventType: eventTypeInput.value,
            hostedBy: hostedByInput.value,
            description: descriptionInput.value,
            address: addressInput.value
        })
    })

    if (response.status === 204) {
        updateButton.disabled = true
    } else {
        alert("Something went wrong!")
    }
}

updateButton?.addEventListener("click", updateEvent)

eventTypeInput?.addEventListener("input", () => updateButton.disabled = false)
hostedByInput?.addEventListener("input", () => updateButton.disabled = false)
descriptionInput?.addEventListener("input", () => updateButton.disabled = false)
addressInput?.addEventListener("input", () => updateButton.disabled = false)

// add event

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

// confirm event

const confirmButtons = document.getElementsByClassName("confirm-btn")

for (const confirmButton of confirmButtons) {
    confirmButton.addEventListener("click", confirmEvent)
}

async function confirmEvent(event) {

    const button = event.target.closest("button")
    const tableRow = button.closest(".event-card")

    const eventId =
        tableRow.id.substring(tableRow.id.lastIndexOf('-') + 1)

    const response = await fetch(`/api/events/${eventId}/verify`, {
        method: "PATCH"
    })

    if (response.status === 204) {

        const confirmBtn = tableRow.querySelector(".confirm-btn")
        const declineBtn = tableRow.querySelector(".decline-btn")
        const deleteBtn = tableRow.querySelector(".delete-btn")

        confirmBtn.classList.add("d-none")
        declineBtn.classList.add("d-none")
        deleteBtn.classList.remove("d-none")

        const verifiedBadge = tableRow.querySelector(".verified-status")
        verifiedBadge.textContent = "Verified"
        verifiedBadge.classList.remove("pending")
        verifiedBadge.classList.add("verified")

    } else {
        alert("Could not confirm event")
    }
}

// decline event

const declineButtons = document.getElementsByClassName("decline-btn")

for (const declineButton of declineButtons) {
    declineButton.addEventListener("click", deleteEvent)
}

// delete event

const deleteButtons = document.getElementsByClassName("delete-btn")

for (const deleteButton of deleteButtons) {
    deleteButton.addEventListener("click", deleteEvent)
}

async function deleteEvent(event) {

    const button = event.target.closest("button")
    const tableRow = button.closest(".event-card")

    const eventId =
        tableRow.id.substring(tableRow.id.lastIndexOf('-') + 1)

    const response = await fetch(`/api/events/${eventId}`, {
        method: "DELETE"
    })

    if (response.status === 204) {
        tableRow.remove()
    } else {
        alert(`Couldn't delete event ${eventId}`)
    }
}
