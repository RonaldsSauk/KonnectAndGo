const modal = document.getElementById('createChatModal');
const reportModal = document.getElementById('reportChatModal');
let reportingChatId = null;

document.getElementById('openCreateChat').addEventListener('click', () => modal.classList.add('open'));

function closeModal() {
    modal.classList.remove('open');
    document.getElementById('chatTitleInput').value = '';
}

document.getElementById('cancelCreateChat').addEventListener('click', closeModal);
modal.addEventListener('click', (e) => { if (e.target === modal) closeModal(); });

document.getElementById('confirmCreateChat').addEventListener('click', async () => {
    const titleInput = document.getElementById('chatTitleInput');
    const title = titleInput.value.trim();
    if (!title) return;

    const response = await fetch('/api/chats', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title })
    });

    if (response.status === 201) {
        const chat = await response.json();
        const li = document.createElement('li');
        li.className = 'chat-item-container';
        li.setAttribute('data-chat-id', chat.groupChatId);
        li.innerHTML = `
            <a class="chat-list-item" href="/chat/${chat.groupChatId}">
                <span class="chat-list-icon">💬</span>
                <span>${chat.groupTitle}</span>
            </a>
            <button class="chat-menu-btn" aria-label="Chat options">...</button>
            <div class="chat-menu" style="display:none;">
                <button class="chat-menu-option" data-action="report" aria-label="Report">🚩</button>
                <button class="chat-menu-option" data-action="delete" aria-label="Delete">🗑️</button>
            </div>
        `;
        document.getElementById('chatList').appendChild(li);
        setupMenuHandlers(li);
        closeModal();
    } else {
        alert('Failed to create chat');
    }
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
                const res = await fetch(`/api/chats/${chatId}`, { method: 'DELETE' });
                if (res.ok) {
                    container.remove();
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
