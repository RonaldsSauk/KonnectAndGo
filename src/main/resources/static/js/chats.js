// WebSocket and unread message handling
// Use global variables (shared with footer-unread-indicator.js)
window.stompClient = window.stompClient || null;
window.unreadCounts = window.unreadCounts || new Map();
let currentUserId = null;

// Initialize current user ID from page data
function initCurrentUserId() {
    const pageData = document.getElementById('pageData');
    if (pageData && pageData.dataset.currentUserId) {
        currentUserId = parseInt(pageData.dataset.currentUserId);
    }
}

// Connect to WebSocket
function connectWebSocket() {
    // Skip if already connecting or connected
    if (window.stompClient && window.stompClient.connected) return;

    const socket = new SockJS('/gs-guide-websocket');
    window.stompClient = Stomp.over(socket);
    window.stompClient.connect({}, (frame) => {
        window.stompClient.subscribe('/user/queue/unread-count', (message) => {
            try {
                const unreadDto = JSON.parse(message.body);
                updateUnreadBadge(unreadDto.groupChatId, unreadDto.unreadCount);
            } catch (e) {
                // Ignore parse errors
            }
        });

        window.stompClient.subscribe('/user/queue/chat-list-update', (message) => {
            try {
                const chatUpdate = JSON.parse(message.body);
                handleChatListUpdate(chatUpdate);
            } catch (e) {
                console.error('Error parsing chat list update:', e);
            }
        });

        loadUnreadCounts();
    }, (error) => {
        setTimeout(connectWebSocket, 5000);
    });
}

// Load unread counts from API
async function loadUnreadCounts() {
    try {
        const response = await fetch('/api/chats/unread-counts');
        if (response.ok) {
            const unreadList = await response.json();
            unreadList.forEach(item => {
                window.unreadCounts.set(item.groupChatId, item.unreadCount);
                updateUnreadBadge(item.groupChatId, item.unreadCount);
            });
            updateFooterUnreadIndicator();
        }
    } catch (err) {
        // Silent fail
    }
}

// Update the unread badge for a specific chat
function updateUnreadBadge(chatId, count) {
    const chatItem = document.querySelector(`[data-chat-id="${chatId}"]`);
    if (chatItem) {
        const badge = chatItem.querySelector('.unread-badge');
        if (badge) {
            if (count > 0) {
                badge.textContent = count > 99 ? '99+' : count;
                badge.classList.add('visible');
            } else {
                badge.classList.remove('visible');
            }
        }
    }
    updateFooterUnreadIndicator();
}

// Update footer unread indicator based on any unread messages
function updateFooterUnreadIndicator() {
    const unreadDot = document.getElementById('unreadDot');
    if (!unreadDot) return;

    const hasUnread = Array.from(window.unreadCounts.values()).some(count => count > 0);
    if (hasUnread) {
        unreadDot.classList.add('active');
    } else {
        unreadDot.classList.remove('active');
    }
}

// Handle chat list update from WebSocket (move chat to top)
function handleChatListUpdate(chatUpdate) {
    const chatList = document.getElementById('chatList');
    if (!chatList) return;

    const chatItem = chatList.querySelector(`[data-chat-id="${chatUpdate.groupChatId}"]`);
    if (chatItem) {
        // Move the chat item to the top of the list
        chatList.insertBefore(chatItem, chatList.firstChild);
    }
}

// Mark chat as read when clicking on it
function markChatAsRead(chatId) {
    if (window.stompClient && window.stompClient.connected) {
        window.stompClient.send(`/app/chat/${chatId}/mark-read`, {});
        window.unreadCounts.set(chatId, 0);
        updateFooterUnreadIndicator();
    }
}

// Search functionality
document.getElementById('chatSearch').addEventListener('input', function() {
    const q = this.value.toLowerCase();
    document.querySelectorAll('#chatList li').forEach(li => {
        const text = li.textContent.toLowerCase();
        li.style.display = text.includes(q) ? '' : 'none';
    });
});

// Modal state
let reportingChatId = null;
let currentViewingChatId = null;
let pendingRemovalChatId = null;
let pendingRemovalUserId = null;
let allUsers = [];
let currentChatMembers = [];
let selectedUsersForGroup = new Set();

const reportModal = document.getElementById('reportChatModal');
const membersModal = document.getElementById('chatMembersModal');
const addMembersModal = document.getElementById('addMembersModal');
const confirmRemoveModal = document.getElementById('confirmRemoveModal');
const startConversationOverlay = document.getElementById('startConversationOverlay');
const groupToggle = document.getElementById('groupToggle');

// New Chat button
document.getElementById('openNewChat').addEventListener('click', () => {
    startConversationOverlay.classList.add('open');
    groupToggle.classList.remove('active');
    selectedUsersForGroup.clear();
    document.getElementById('conversationSearch').value = '';
    loadAllUsers();
});

// Toggle handler
groupToggle.addEventListener('click', (e) => {
    e.preventDefault();
    groupToggle.classList.toggle('active');
    selectedUsersForGroup.clear();
    renderSearchResults(allUsers);
});

// Close modal
document.getElementById('closeStartConversation').addEventListener('click', () => {
    startConversationOverlay.classList.remove('open');
    selectedUsersForGroup.clear();
});

startConversationOverlay.addEventListener('click', (e) => {
    if (e.target === startConversationOverlay) {
        startConversationOverlay.classList.remove('open');
        selectedUsersForGroup.clear();
    }
});

async function loadAllUsers() {
    try {
        const res = await fetch('/api/chats/users');
        if (res.ok) {
            allUsers = await res.json();
            // Filter out the current user
            allUsers = allUsers.filter(u => u.userId !== currentUserId);
            renderSearchResults(allUsers);
        }
    } catch (err) {
        console.error('Error loading users', err);
    }
}

function renderSearchResults(users) {
    const resultsList = document.getElementById('searchResultsList');
    resultsList.innerHTML = '';
    const isGroupMode = groupToggle.classList.contains('active');

    users.forEach(user => {
        const li = document.createElement('li');
        li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px;';

        const isSelected = selectedUsersForGroup.has(user.userId);
        const buttonText = isSelected ? 'Added' : (isGroupMode ? 'Add' : 'Chat');
        const buttonColor = isSelected ? '#34c759' : 'var(--color-accent)';
        const buttonTextColor = isSelected ? 'white' : 'var(--color-bg)';
        const isDisabled = isGroupMode && isSelected;

        li.innerHTML = `
            <span>
                <strong>${user.firstName} ${user.lastName}</strong>
                <small style="color:var(--color-muted); margin-left:8px;">${user.email}</small>
            </span>
            <button style="background:${buttonColor}; color:${buttonTextColor}; border:none; border-radius:20px; padding:6px 16px; cursor:${isDisabled ? 'pointer' : 'pointer'}; font-weight:500; font-size:0.9rem; transition: all 0.2s; opacity:${isDisabled ? '1' : '1'};">${buttonText}</button>
        `;

        const button = li.querySelector('button');
        button.addEventListener('click', async (e) => {
            e.preventDefault();
            e.stopPropagation();

            if (isGroupMode) {
                // Group mode: toggle user selection (only allow adding, not if already added)
                if (isSelected) {
                    selectedUsersForGroup.delete(user.userId);
                } else {
                    selectedUsersForGroup.add(user.userId);
                }
                renderSearchResults(users);
            } else {
                // DM mode: create/open DM
                try {
                    window.location.href = `/dm/${user.userId}`;
                } catch (err) {
                    console.error('Error creating DM:', err);
                }
            }
        });

        resultsList.appendChild(li);
    });

    // Add create group button if in group mode with users selected
    if (isGroupMode && selectedUsersForGroup.size > 0) {
        const createBtnContainer = document.createElement('div');
        createBtnContainer.style.cssText = 'position: sticky; bottom: 0; background: var(--color-surface); padding: 12px 0; border-top: 1px solid var(--color-bg); margin-top: 12px;';

        const createBtn = document.createElement('button');
        createBtn.style.cssText = 'width: 100%; background:var(--color-accent); color:var(--color-bg); border:none; border-radius:12px; padding:12px; cursor:pointer; font-weight:500;';
        createBtn.textContent = 'Create Group';
        createBtn.addEventListener('click', showGroupNameModal);

        createBtnContainer.appendChild(createBtn);
        resultsList.appendChild(createBtnContainer);
    }
}

const groupNameModal = document.getElementById('groupNameModal');
const groupNameInput = document.getElementById('groupNameInput');

function showGroupNameModal() {
    groupNameInput.value = '';
    groupNameModal.classList.add('open');
    groupNameInput.focus();
}

document.getElementById('closeGroupNameModal').addEventListener('click', () => {
    groupNameModal.classList.remove('open');
});

document.getElementById('cancelGroupName').addEventListener('click', () => {
    groupNameModal.classList.remove('open');
});

groupNameModal.addEventListener('click', (e) => {
    if (e.target === groupNameModal) groupNameModal.classList.remove('open');
});

document.getElementById('confirmGroupName').addEventListener('click', async () => {
    const groupName = groupNameInput.value.trim();
    if (!groupName) {
        alert('Please enter a group name');
        return;
    }

    await createGroupChat(groupName);
});

// Allow Enter key to confirm
groupNameInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        document.getElementById('confirmGroupName').click();
    }
});

async function createGroupChat(groupName) {
    try {
        // Create the group chat
        const response = await fetch('/api/chats', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title: groupName })
        });

        if (response.status !== 201) {
            alert('Failed to create group');
            return;
        }

        const chat = await response.json();
        const groupChatId = chat.groupChatId;

        // Add selected users to the group
        for (const userId of selectedUsersForGroup) {
            await fetch(`/api/chats/${groupChatId}/members`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ userId })
            });
        }

        // Close modals and redirect
        groupNameModal.classList.remove('open');
        startConversationOverlay.classList.remove('open');
        selectedUsersForGroup.clear();
        location.reload();
    } catch (err) {
        console.error('Error creating group:', err);
        alert('Error creating group');
    }
}

document.getElementById('conversationSearch').addEventListener('input', function () {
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
        const isOpen = menu.classList.contains('open');

        document.querySelectorAll('.chat-menu').forEach(m => m.classList.remove('open'));
        if (!isOpen) menu.classList.add('open');
    });

    const options = container.querySelectorAll('.chat-menu-option');
    options.forEach(option => {
        option.addEventListener('click', async (e) => {
            e.preventDefault();
            e.stopPropagation();
            const action = option.dataset.action;
            const chatId = container.dataset.chatId;
            const isDirect = container.dataset.isDirect === 'true';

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
            } else if (action === 'members' && !isDirect) {
                await loadAndShowMembers(chatId);
            }
        });
    });
}

document.querySelectorAll('.chat-item-container').forEach(container => {
    setupMenuHandlers(container);
});

document.addEventListener('click', () => {
    document.querySelectorAll('.chat-menu').forEach(m => m.classList.remove('open'));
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
        currentViewingChatId = chatId;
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
                        confirmRemoveModal.classList.add('open');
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

const addMembersBtn = document.getElementById('addMembersBtn');
if (addMembersBtn) {
    addMembersBtn.addEventListener('click', async () => {
        if (membersModal) {
            membersModal.classList.remove('open');
        }
        await loadAndShowAddMembersModal(currentViewingChatId);
    });
}

if (membersModal) {
    membersModal.addEventListener('click', (e) => {
        if (e.target === membersModal) {
            membersModal.classList.remove('open');
        }
    });
}

// Add members modal handlers
async function loadAndShowAddMembersModal(chatId) {
    try {
        const memberRes = await fetch(`/api/chats/${chatId}/members`);
        if (!memberRes.ok) return;
        currentChatMembers = await memberRes.json();

        const usersRes = await fetch('/api/chats/users');
        if (!usersRes.ok) return;
        allUsers = await usersRes.json();

        renderAvailableUsers();
        if (addMembersModal) {
            addMembersModal.classList.add('open');
        }
    } catch (err) {
        console.error('Error loading users:', err);
    }
}

function renderAvailableUsers(filter = '') {
    const userList = document.getElementById('userList');
    userList.innerHTML = '';

    const currentMemberIds = currentChatMembers.map(m => m.userId);
    const availableUsers = allUsers.filter(user =>
        !currentMemberIds.includes(user.userId) &&
        user.userId !== currentUserId &&
        user.firstName &&
        (user.firstName.toLowerCase().includes(filter.toLowerCase()) ||
         user.lastName.toLowerCase().includes(filter.toLowerCase()) ||
         user.email.toLowerCase().includes(filter.toLowerCase()))
    );

    if (availableUsers.length === 0) {
        userList.innerHTML = '<li style="color:var(--color-muted); text-align:center; padding:20px;">No available users</li>';
        return;
    }

    availableUsers.forEach(user => {
        const li = document.createElement('li');
        li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px; cursor:pointer;';
        li.innerHTML = `
            <span>
                <strong>${user.firstName} ${user.lastName}</strong>
                <small style="color:var(--color-muted); margin-left:8px;">${user.email}</small>
            </span>
            <button style="background:none; border:none; color:var(--color-accent); cursor:pointer; font-size:1.2rem; padding:4px;">+</button>
        `;
        li.addEventListener('click', async () => {
            await addMemberToChat(currentViewingChatId, user.userId);
            currentChatMembers.push(user);
            renderAvailableUsers(document.getElementById('userSearchInput').value);
        });
        userList.appendChild(li);
    });
}

async function addMemberToChat(chatId, userId) {
    try {
        const res = await fetch(`/api/chats/${chatId}/members`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId })
        });

        if (res.ok) {
            renderAvailableUsers(document.getElementById('userSearchInput').value);
        } else if (res.status === 409) {
            console.error('User is already a member of this chat');
            renderAvailableUsers(document.getElementById('userSearchInput').value);
        } else {
            console.error('Failed to add member. Status:', res.status);
        }
    } catch (err) {
        console.error('Error adding member:', err);
    }
}

const userSearchInput = document.getElementById('userSearchInput');
if (userSearchInput) {
    userSearchInput.addEventListener('input', (e) => {
        renderAvailableUsers(e.target.value);
    });
}

const cancelAddMembersBtn = document.getElementById('cancelAddMembers');
if (cancelAddMembersBtn) {
    cancelAddMembersBtn.addEventListener('click', () => {
        if (addMembersModal) {
            addMembersModal.classList.remove('open');
        }
        document.getElementById('userSearchInput').value = '';
    });
}

if (addMembersModal) {
    addMembersModal.addEventListener('click', (e) => {
        if (e.target === addMembersModal) {
            addMembersModal.classList.remove('open');
            document.getElementById('userSearchInput').value = '';
        }
    });
}

// Confirmation modal handlers
function closeConfirmRemoveModal() {
    confirmRemoveModal.classList.remove('open');
    pendingRemovalChatId = null;
    pendingRemovalUserId = null;
}

document.getElementById('closeConfirmRemoveModal').addEventListener('click', closeConfirmRemoveModal);

document.getElementById('cancelRemoveBtn').addEventListener('click', closeConfirmRemoveModal);

document.getElementById('confirmRemoveBtn').addEventListener('click', async () => {
    if (pendingRemovalChatId && pendingRemovalUserId) {
        confirmRemoveModal.classList.remove('open');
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

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    initCurrentUserId();
    connectWebSocket();

    document.querySelectorAll('.chat-list-item').forEach(link => {
        link.addEventListener('click', (e) => {
            const chatItem = e.currentTarget.closest('.chat-item-container');
            const chatId = parseInt(chatItem.dataset.chatId);
            markChatAsRead(chatId);
        });
    });
});
