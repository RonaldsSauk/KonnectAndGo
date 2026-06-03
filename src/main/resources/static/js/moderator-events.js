document.addEventListener('click', (e) => {
    if (e.target.closest('[data-action="close-modal"]')) {
        e.target.closest('.edit-modal').style.display = 'none';
    }
});

// Accept event
const acceptButtons = document.getElementsByClassName("accept-btn")

for (const acceptButton of acceptButtons) {
    acceptButton.addEventListener("click", acceptEvent)
}

async function acceptEvent(event) {
    const button = event.target.closest("button")
    const eventCard = button.closest(".event-card")
    const eventId = eventCard.id.substring(eventCard.id.lastIndexOf('-') + 1)

    const response = await fetch(`/api/events/${eventId}/verify`, {
        method: "PATCH"
    })

    if (response.status === 204) {
        updateEventStatus(eventCard, true)
    } else {
        alert("Could not accept event")
    }
}

// Decline event (delete)
const declineButtons = document.getElementsByClassName("decline-btn")

for (const declineButton of declineButtons) {
    declineButton.addEventListener("click", deleteEvent)
}

// Delete event
const deleteButtons = document.getElementsByClassName("delete-btn")

for (const deleteButton of deleteButtons) {
    deleteButton.addEventListener("click", deleteEvent)
}

async function deleteEvent(event) {
    const button = event.target.closest("button")
    const eventCard = button.closest(".event-card")
    const eventId = eventCard.id.substring(eventCard.id.lastIndexOf('-') + 1)

    if (!confirm("Are you sure you want to delete this event?")) {
        return
    }

    const response = await fetch(`/api/events/${eventId}`, {
        method: "DELETE"
    })

    if (response.status === 204) {
        eventCard.remove()
    } else {
        alert(`Couldn't delete event ${eventId}`)
    }
}

// Edit event
function attachEditButtonListener(editButton) {
    editButton.addEventListener("click", function() {
        const eventCard = this.closest(".event-card")
        const eventId = eventCard.id.substring(eventCard.id.lastIndexOf('-') + 1)
        const modal = document.getElementById("editModal" + eventId)
        if (modal) {
            modal.style.display = "block"
        }
    })
}

const editButtons = document.getElementsByClassName("edit-btn")
for (const editButton of editButtons) {
    attachEditButtonListener(editButton)
}

// Close modal when clicking outside
window.addEventListener("click", function(event) {
    if (event.target.classList.contains("edit-modal")) {
        event.target.style.display = "none"
    }
})

// Save edit
function attachSaveEditListener(saveBtn) {
    saveBtn.addEventListener("click", saveEventEdit)
}

const saveEditButtons = document.getElementsByClassName("save-edit-btn")
for (const saveEditBtn of saveEditButtons) {
    attachSaveEditListener(saveEditBtn)
}

async function saveEventEdit(event) {
    const button = event.target.closest("button")
    const form = button.closest(".edit-form")
    const eventId = form.querySelector(".event-id-input").value
    const eventType = form.querySelector(".edit-event-type").value
    const hostedBy = form.querySelector(".edit-hosted-by").value
    const description = form.querySelector(".edit-description").value
    const address = form.querySelector(".edit-address").value

    try {
        // Geocode the address
        const geocodeRes = await fetch(`/api/geocode?address=${encodeURIComponent(address)}`)
        if (!geocodeRes.ok) {
            alert("Could not geocode address. Please enter a valid address.")
            return
        }
        const geocodeData = await geocodeRes.json()
        if (!geocodeData.valid) {
            alert(`Address error: ${geocodeData.message}`)
            return
        }

        const response = await fetch(`/api/events/${eventId}`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                eventType: eventType,
                hostedBy: hostedBy,
                description: description,
                location: {
                    address: geocodeData.address,
                    latitude: geocodeData.latitude,
                    longitude: geocodeData.longitude
                }
            })
        })

        if (response.status === 204) {
            const eventCard = document.getElementById("event-" + eventId)
            const eventTypeSpan = eventCard.querySelector(".event-type")
            const descField = eventCard.querySelector(".event-field:nth-child(2) .event-value")
            const addrField = eventCard.querySelector(".event-field:nth-child(3) .event-value")

            eventTypeSpan.textContent = eventType
            descField.textContent = description
            addrField.textContent = geocodeData.address

            form.closest(".edit-modal").style.display = "none"
        } else {
            alert("Could not update event")
        }
    } catch (error) {
        alert("Error: " + error.message)
    }
}

function updateEventStatus(eventCard, isVerified) {
    const statusBadge = eventCard.querySelector(".event-status-badge")
    const actionsDiv = eventCard.querySelector(".event-actions")

    // Update card classes
    eventCard.classList.remove("pending", "verified")
    eventCard.classList.add(isVerified ? "verified" : "pending")
    eventCard.dataset.verified = isVerified.toString()

    // Update status badge
    statusBadge.classList.remove("status-pending", "status-verified")
    statusBadge.classList.add(isVerified ? "status-verified" : "status-pending")
    statusBadge.textContent = isVerified ? "Verified" : "Pending"

    // Update action buttons
    if (isVerified) {
        actionsDiv.innerHTML = '<button type="button" class="btn btn-danger delete-btn">Delete</button>'
        actionsDiv.querySelector(".delete-btn").addEventListener("click", deleteEvent)
    } else {
        actionsDiv.innerHTML = `
            <button type="button" class="btn btn-resolve accept-btn">Accept</button>
            <button type="button" class="btn btn-reject decline-btn">Decline</button>
            <button type="button" class="btn btn-secondary edit-btn">Edit</button>
        `
        actionsDiv.querySelector(".accept-btn").addEventListener("click", acceptEvent)
        actionsDiv.querySelector(".decline-btn").addEventListener("click", deleteEvent)
        const newEditBtn = actionsDiv.querySelector(".edit-btn")
        attachEditButtonListener(newEditBtn)
    }
}

// Filter functionality
const filterButtons = document.querySelectorAll(".filter-btn")
const eventCards = document.querySelectorAll(".event-card")

function applyFilter(filter) {
    eventCards.forEach(card => {
        const cardVerified = card.dataset.verified === "true"
        let shouldShow = false

        if (filter === "all") {
            shouldShow = true
        } else if (filter === "pending" && !cardVerified) {
            shouldShow = true
        } else if (filter === "verified" && cardVerified) {
            shouldShow = true
        }

        card.style.display = shouldShow ? "block" : "none"
    })
}

filterButtons.forEach(button => {
    button.addEventListener("click", function() {
        const filter = this.dataset.filter

        filterButtons.forEach(b => b.classList.remove("filter-active"))
        this.classList.add("filter-active")

        applyFilter(filter)
    })
})
