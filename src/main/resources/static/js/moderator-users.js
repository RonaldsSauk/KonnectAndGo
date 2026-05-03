function getUserStatus(userCard) {
    const isActive = userCard.dataset.active === "true"
    const isSuspended = userCard.dataset.suspended === "true"
    const isBlocked = userCard.dataset.blocked === "true"

    if (isActive && !isSuspended && !isBlocked) {
        return "active"
    } else if (isSuspended) {
        return "suspended"
    } else if (isBlocked) {
        return "blocked"
    } else {
        return "inactive"
    }
}

// Initialize user card classes and badges on page load
document.querySelectorAll(".user-card").forEach(card => {
    const status = getUserStatus(card)
    card.classList.add(status)

    const badge = card.querySelector(".user-status-badge")
    badge.classList.add(`status-${status}`)
    badge.textContent = status.charAt(0).toUpperCase() + status.slice(1)
})

// Suspend user
const suspendButtons = document.getElementsByClassName("suspend-btn")

for (const suspendButton of suspendButtons) {
    suspendButton.addEventListener("click", suspendUser)
}

async function suspendUser(event) {
    const button = event.target.closest("button")
    const userCard = button.closest(".user-card")
    const userId = userCard.id.substring(userCard.id.lastIndexOf('-') + 1)

    if (!confirm("Are you sure you want to suspend this user?")) {
        return
    }

    const response = await fetch(`/api/users/${userId}/suspend`, {
        method: "PATCH"
    })

    if (response.status === 204) {
        userCard.dataset.suspended = "true"
        userCard.dataset.active = "false"
        updateUserCard(userCard)
    } else {
        alert("Could not suspend user")
    }
}

// Block user
const blockButtons = document.getElementsByClassName("block-btn")

for (const blockButton of blockButtons) {
    blockButton.addEventListener("click", blockUser)
}

async function blockUser(event) {
    const button = event.target.closest("button")
    const userCard = button.closest(".user-card")
    const userId = userCard.id.substring(userCard.id.lastIndexOf('-') + 1)

    if (!confirm("Are you sure you want to block this user?")) {
        return
    }

    const response = await fetch(`/api/users/${userId}/block`, {
        method: "PATCH"
    })

    if (response.status === 204) {
        userCard.dataset.blocked = "true"
        userCard.dataset.active = "false"
        updateUserCard(userCard)
    } else {
        alert("Could not block user")
    }
}

// Activate user
const activateButtons = document.getElementsByClassName("activate-btn")

for (const activateButton of activateButtons) {
    activateButton.addEventListener("click", activateUser)
}

async function activateUser(event) {
    const button = event.target.closest("button")
    const userCard = button.closest(".user-card")
    const userId = userCard.id.substring(userCard.id.lastIndexOf('-') + 1)

    const response = await fetch(`/api/users/${userId}/activate`, {
        method: "PATCH"
    })

    if (response.status === 204) {
        userCard.dataset.active = "true"
        userCard.dataset.suspended = "false"
        userCard.dataset.blocked = "false"
        updateUserCard(userCard)
    } else {
        alert("Could not activate user")
    }
}

function updateUserCard(userCard) {
    const status = getUserStatus(userCard)

    // Update classes
    userCard.classList.remove("active", "suspended", "blocked", "inactive")
    userCard.classList.add(status)

    // Update status badge
    const statusBadge = userCard.querySelector(".user-status-badge")
    statusBadge.classList.remove("status-active", "status-suspended", "status-blocked", "status-inactive")
    statusBadge.classList.add(`status-${status}`)
    statusBadge.textContent = status.charAt(0).toUpperCase() + status.slice(1)

    // Update buttons
    const actions = userCard.querySelector(".user-actions")
    if (status === "active") {
        actions.innerHTML = `
            <button type="button" class="btn btn-suspend suspend-btn">Suspend</button>
            <button type="button" class="btn btn-block block-btn">Block</button>
        `
        actions.querySelector(".suspend-btn").addEventListener("click", suspendUser)
        actions.querySelector(".block-btn").addEventListener("click", blockUser)
    } else {
        actions.innerHTML = `
            <button type="button" class="btn btn-resolve activate-btn">Activate</button>
        `
        actions.querySelector(".activate-btn").addEventListener("click", activateUser)
    }
}

// Filter functionality
const filterButtons = document.querySelectorAll(".filter-btn")
const userCards = document.querySelectorAll(".user-card")

function applyFilter(filter) {
    userCards.forEach(card => {
        const status = getUserStatus(card)
        let shouldShow = false

        if (filter === "all") {
            shouldShow = true
        } else if (filter === status) {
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
