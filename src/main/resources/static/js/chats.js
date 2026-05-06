const modal = document.getElementById('createChatModal');
const reportModal = document.getElementById('reportChatModal');
const membersModal = document.getElementById('chatMembersModal');
const confirmRemoveModal = document.getElementById('confirmRemoveModal');
let reportingChatId = null;

const pageData = document.getElementById('pageData');
const currentUserId = parseInt(pageData.dataset.currentUserId);

let pendingRemovalChatId = null;
let pendingRemovalUserId = null;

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
                <button class="chat-menu-option" data-action="members" aria-label="Members">👥</button>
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
            } else if (action === 'members') {
                await loadAndShowMembers(chatId);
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

// Members modal handlers
async function loadAndShowMembers(chatId) {
    try {
        const res = await fetch(`/api/chats/${chatId}/members`);
        if (res.ok) {
            const members = await res.json();
            const membersList = document.getElementById('chatMembersList');
            membersList.innerHTML = '';
            const currentUserIsAdmin = members.some(m => m.userId === currentUserId && m.isAdmin);

            members.forEach(member => {
                const li = document.createElement('li');
                li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px;';
                const canRemove = currentUserIsAdmin && member.userId !== currentUserId && !member.isAdmin;
                li.innerHTML = `
                    <span>
                        <strong>${member.firstName} ${member.lastName}</strong>
                        <small style="color:var(--color-muted); margin-left:8px;">${member.email}</small>
                        ${member.isAdmin ? '<small style="color:var(--color-accent); margin-left:8px; font-weight:500;">👑 Host</small>' : ''}
                    </span>
                    ${canRemove ? `<button data-user-id="${member.userId}" style="background:none; border:none; color:var(--color-muted); cursor:pointer; font-size:1.2rem; padding:4px;">✕</button>` : ''}
                `;
                membersList.appendChild(li);

                const removeBtn = li.querySelector('button[data-user-id]');
                if (removeBtn) {
                    removeBtn.addEventListener('click', (e) => {
                        e.preventDefault();
                        e.stopPropagation();
                        pendingRemovalChatId = chatId;
                        pendingRemovalUserId = removeBtn.dataset.userId;
                        confirmRemoveModal.style.display = 'flex';
                    });
                }
            });
            if (membersModal) {
                membersModal.classList.add('open');
            }
        } else {
            console.error('Failed to load members:', res.status);
        }
    } catch (err) {
        console.error('Error loading members:', err);
    }
}

async function removeMemberFromChat(chatId, userIdToRemove) {
    try {
        const res = await fetch(`/api/chats/${chatId}/members/${userIdToRemove}`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' }
        });

        if (res.ok) {
            const membersList = document.getElementById('chatMembersList');
            const removeBtn = membersList.querySelector(`button[data-user-id="${userIdToRemove}"]`);
            if (removeBtn) {
                removeBtn.closest('li').remove();
            }
        } else if (res.status === 403) {
            alert('You do not have permission to remove members');
        } else {
            alert('Failed to remove member: ' + res.status);
        }
    } catch (err) {
        console.error('Error removing member:', err);
        alert('Error removing member: ' + err.message);
    }
}

const closeMembersBtn = document.getElementById('closeChatMembers');
if (closeMembersBtn) {
    closeMembersBtn.addEventListener('click', () => {
        if (membersModal) {
            membersModal.classList.remove('open');
        }
    });
}

if (membersModal) {
    membersModal.addEventListener('click', (e) => {
        if (e.target === membersModal) {
            membersModal.classList.remove('open');
        }
    });
}

// Confirmation modal handlers
function closeConfirmRemoveModal() {
    confirmRemoveModal.style.display = 'none';
    pendingRemovalChatId = null;
    pendingRemovalUserId = null;
}

document.getElementById('closeConfirmRemoveModal').addEventListener('click', closeConfirmRemoveModal);

document.getElementById('cancelRemoveBtn').addEventListener('click', closeConfirmRemoveModal);

document.getElementById('confirmRemoveBtn').addEventListener('click', async () => {
    if (pendingRemovalChatId && pendingRemovalUserId) {
        confirmRemoveModal.style.display = 'none';
        await removeMemberFromChat(pendingRemovalChatId, pendingRemovalUserId);
        pendingRemovalChatId = null;
        pendingRemovalUserId = null;
    }
});

if (confirmRemoveModal) {
    confirmRemoveModal.addEventListener('click', (e) => {
        if (e.target === confirmRemoveModal) {
            closeConfirmRemoveModal();
        }
    });
}
