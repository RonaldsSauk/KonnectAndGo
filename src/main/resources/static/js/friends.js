document.getElementById('friendSearch').addEventListener('input', function() {
    const q = this.value.toLowerCase();
    document.querySelectorAll('#friendList li').forEach(li => {
        const text = li.textContent.toLowerCase();
        li.style.display = text.includes(q) ? '' : 'none';
    });
});

// Start Conversation Modal
const modal = document.getElementById('startConversationOverlay');
const openBtn = document.getElementById('openStartConversation');
const closeBtn = document.getElementById('closeStartConversation');
const searchInput = document.getElementById('conversationSearch');
const resultsList = document.getElementById('searchResultsList');

let allUsers = [];

openBtn.addEventListener('click', () => {
    modal.style.display = 'flex';
    loadAllUsers();
    searchInput.focus();
});

closeBtn.addEventListener('click', () => {
    modal.style.display = 'none';
    searchInput.value = '';
});

modal.addEventListener('click', (e) => {
    if (e.target === modal) modal.style.display = 'none';
});

async function loadAllUsers() {
    try {
        const res = await fetch('/api/chats/users');
        if (res.ok) {
            allUsers = await res.json();
            renderSearchResults(allUsers);
        }
    } catch (err) {
        console.error('Error loading users', err);
    }
}

function renderSearchResults(users) {
    resultsList.innerHTML = '';
    users.forEach(user => {
        const li = document.createElement('li');
        li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px; cursor:pointer;';
        li.innerHTML = `
            <span>
                <strong>${user.firstName} ${user.lastName}</strong>
                <small style="color:var(--color-muted); margin-left:8px;">${user.email}</small>
            </span>
        `;
        li.addEventListener('click', () => {
            window.location.href = `/dm/${user.userId}`;
        });
        resultsList.appendChild(li);
    });
}

searchInput.addEventListener('input', function () {
    const q = this.value.toLowerCase();
    const filtered = allUsers.filter(u =>
        `${u.firstName} ${u.lastName}`.toLowerCase().includes(q) ||
        u.email.toLowerCase().includes(q)
    );
    renderSearchResults(filtered);
});
