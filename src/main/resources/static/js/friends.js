document.getElementById('friendSearch').addEventListener('input', function() {
    const q = this.value.toLowerCase();
    document.querySelectorAll('#friendList li').forEach(li => {
        const text = li.textContent.toLowerCase();
        li.style.display = text.includes(q) ? '' : 'none';
    });
});

let reportingChatId = null;
const reportModal = document.getElementById('reportChatModal');

// Start Conversation Modal
const modal = document.getElementById('startConversationOverlay');
const openBtn = document.getElementById('openStartConversation');
const closeBtn = document.getElementById('closeStartConversation');
const searchInput = document.getElementById('conversationSearch');
const resultsList = document.getElementById('searchResultsList');

let allUsers = [];
let existingChatUserIds = [];

openBtn.addEventListener('click', () => {
    modal.style.display = 'flex';
    existingChatUserIds = (modal.dataset.existingUserIds || '').split(',').filter(id => id.trim()).map(Number);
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
            allUsers = allUsers.filter(u => !existingChatUserIds.includes(u.userId));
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
        li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px;';
        li.innerHTML = `
            <span>
                <strong>${user.firstName} ${user.lastName}</strong>
                <small style="color:var(--color-muted); margin-left:8px;">${user.email}</small>
            </span>
            <button style="background:var(--color-accent); color:var(--color-bg); border:none; border-radius:20px; padding:6px 16px; cursor:pointer; font-weight:500; font-size:0.9rem;">Chat</button>
        `;
        const button = li.querySelector('button');
        button.addEventListener('click', () => {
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

// Chat menu functionality
function setupMenuHandlers(container) {
    const btn = container.querySelector('.chat-menu-btn');
    if (!btn) return;

    btn.addEventListener('click', (e) => {
        e.preventDefault();
        e.stopPropagation();
        const menu = container.querySelector('.chat-menu');
        const isOpen = menu.style.display !== 'none';

        document.querySelectorAll('.chat-menu').forEach(m => m.style.display = 'none');
        menu.style.display = isOpen ? 'none' : 'flex';
    });

    const options = container.querySelectorAll('.chat-menu-option');
    options.forEach(option => {
        option.addEventListener('click', async (e) => {
            e.preventDefault();
            e.stopPropagation();
            const action = option.dataset.action;
            const chatId = container.dataset.chatId;

            if (action === 'delete') {
                try {
                    const res = await fetch(`/api/chats/${chatId}`, { method: 'DELETE' });
                    if (res.ok) {
                        container.remove();
                    } else {
                        console.error('Delete failed:', res.status);
                        alert('Failed to delete chat');
                    }
                } catch (err) {
                    console.error('Delete error:', err);
                    alert('Error deleting chat');
                }
            } else if (action === 'report') {
                reportingChatId = chatId;
                const reasonField = document.getElementById('reportReason');
                if (reasonField) reasonField.value = '';
                if (reportModal) {
                    reportModal.classList.add('open');
                }
            }
        });
    });
}

document.querySelectorAll('.chat-item-container').forEach(container => {
    setupMenuHandlers(container);
});

document.addEventListener('click', () => {
    document.querySelectorAll('.chat-menu').forEach(m => m.style.display = 'none');
});

// Report modal handlers
function closeReportModal() {
    if (reportModal) {
        reportModal.classList.remove('open');
    }
    const reasonField = document.getElementById('reportReason');
    if (reasonField) reasonField.value = '';
    reportingChatId = null;
}

const cancelReportBtn = document.getElementById('cancelReport');
if (cancelReportBtn) {
    cancelReportBtn.addEventListener('click', closeReportModal);
}

if (reportModal) {
    reportModal.addEventListener('click', (e) => { if (e.target === reportModal) closeReportModal(); });
}

document.getElementById('confirmReport').addEventListener('click', async () => {
    const reason = document.getElementById('reportReason').value.trim();
    if (!reason || !reportingChatId) return;

    try {
        const res = await fetch(`/api/chats/${reportingChatId}/report-chat`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ reason })
        });

        if (res.ok) {
            closeReportModal();
        } else {
            console.error('Report failed:', res.status, res.statusText);
        }
    } catch (err) {
        console.error('Report error:', err);
    }
});
