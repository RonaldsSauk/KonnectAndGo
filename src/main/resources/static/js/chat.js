const dataEl = document.getElementById('groupChatData');
const groupChatId = dataEl.dataset.groupChatId;
const currentUserId = parseInt(dataEl.dataset.currentUserId);

let stompClient = null;
let allUsers = [];
let newGroupChatId = null;

// Confirmation modal state
let pendingRemovalChatId = null;
let pendingRemovalUserId = null;
let pendingRemovalListItem = null;

// activeLiveSessions: sessionId -> { sessionId, userId, senderFirstName, endTime (Date), latitude, longitude, mine }
const activeLiveSessions = new Map();
let liveWatch = null;
let liveSessionId = null;
let lastSentAt = 0;
const LIVE_MIN_INTERVAL_MS = 4000;

function connect() {
    const socket = new SockJS('/gs-guide-websocket');
    stompClient = Stomp.over(socket);
    stompClient.connect({}, function () {
        stompClient.subscribe(`/topic/chat/${groupChatId}`, function (frame) {
            const payload = JSON.parse(frame.body);
            if (payload.eventType && payload.sessionId !== undefined) {
                handleLiveEvent(payload);
            } else {
                showMessage(payload);
            }
        });
        // Mark this chat as read for the current user
        stompClient.send(`/app/chat/${groupChatId}/mark-read`, {});
        scrollToBottom();
        loadActiveLiveSessions();
    }, function (error) {
        console.error('WebSocket connection error:', error);
    });
}

function sendMessage() {
    const input = document.getElementById('messageInput');
    const content = input.value.trim();
    if (!content || !stompClient || !stompClient.connected) return;
    stompClient.send(`/app/chat/${groupChatId}`, {}, JSON.stringify({ content }));
    input.value = '';
}

function showMessage(msg) {
    const list = document.getElementById('messageList');

    const isMine = msg.senderId === currentUserId;
    const wrapper = document.createElement('div');
    wrapper.className = `message-wrapper ${isMine ? 'mine' : 'other'}`;
    wrapper.dataset.messageId = msg.messageId;
    wrapper.dataset.senderId = msg.senderId;

    if (!isMine) {
        const sender = document.createElement('span');
        sender.className = 'message-sender';
        sender.textContent = msg.senderFirstName;
        wrapper.appendChild(sender);
    }

    const bubble = document.createElement('div');
    bubble.className = 'message-bubble';

    if (msg.messageType === 'LOCATION') {
        const link = document.createElement('a');
        link.className = 'location-link';
        link.href = `https://www.google.com/maps?q=${msg.latitude},${msg.longitude}`;
        link.target = '_blank';
        link.rel = 'noopener';
        link.textContent = '📍 Shared location';
        bubble.appendChild(link);
    } else {
        const text = document.createElement('span');
        text.textContent = msg.content;
        bubble.appendChild(text);
    }

    const time = document.createElement('span');
    time.className = 'message-time';
    time.textContent = msg.sentAt;
    bubble.appendChild(time);

    wrapper.appendChild(bubble);

    list.appendChild(wrapper);
    scrollToBottom();
}

function scrollToBottom() {
    const list = document.getElementById('messageList');
    list.scrollTop = list.scrollHeight;
}

// ---------------- Location sharing ----------------

const locationBtn = document.getElementById('locationBtn');
const locationMenu = document.getElementById('locationMenu');
const liveTray = document.getElementById('liveLocationTray');

locationBtn.addEventListener('click', (e) => {
    e.stopPropagation();
    const rect = locationBtn.getBoundingClientRect();
    locationMenu.style.bottom = (window.innerHeight - rect.top + 8) + 'px';
    locationMenu.classList.toggle('visible');
});

locationMenu.addEventListener('click', (e) => {
    const action = e.target.closest('[data-action]')?.dataset.action;
    if (!action) return;
    locationMenu.classList.remove('visible');

    if (action === 'send-static') sendStaticLocation();
    else if (action === 'live-15') startLiveLocation('FIFTEEN_MINUTES');
    else if (action === 'live-60') startLiveLocation('ONE_HOUR');
    else if (action === 'live-480') startLiveLocation('EIGHT_HOURS');
    else if (action === 'show-map') openChatMap();
});

document.addEventListener('click', (e) => {
    if (!locationMenu.contains(e.target) && e.target !== locationBtn) {
        locationMenu.classList.remove('visible');
    }
});

function sendStaticLocation() {
    if (!navigator.geolocation) {
        alert('Geolocation is not supported by your browser.');
        return;
    }
    navigator.geolocation.getCurrentPosition(async (pos) => {
        try {
            const res = await fetch('/api/location/send', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    chatId: Number(groupChatId),
                    latitude: pos.coords.latitude,
                    longitude: pos.coords.longitude
                })
            });
            if (!res.ok) alert('Failed to send location.');
        } catch (err) {
            console.error('sendStaticLocation error', err);
            alert('Failed to send location.');
        }
    }, handleGeoError, { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 });
}

async function startLiveLocation(duration) {
    if (!navigator.geolocation) {
        alert('Geolocation is not supported by your browser.');
        return;
    }
    if (liveWatch !== null) {
        alert('You are already sharing your live location.');
        return;
    }
    try {
        const res = await fetch('/api/live/start', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ chatId: Number(groupChatId), duration })
        });
        if (!res.ok) { alert('Failed to start live location.'); return; }
        const session = await res.json();
        liveSessionId = session.sessionId;
        lastSentAt = 0;

        liveWatch = navigator.geolocation.watchPosition((pos) => {
            const now = Date.now();
            if (now - lastSentAt < LIVE_MIN_INTERVAL_MS) return;
            lastSentAt = now;
            fetch('/api/live/update', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    sessionId: liveSessionId,
                    latitude: pos.coords.latitude,
                    longitude: pos.coords.longitude
                })
            }).catch((err) => console.error('live update failed', err));
        }, handleGeoError, { enableHighAccuracy: true, maximumAge: 0, timeout: 15000 });
    } catch (err) {
        console.error('startLiveLocation error', err);
        alert('Failed to start live location.');
    }
}

async function stopLiveLocation(sessionId) {
    const id = sessionId ?? liveSessionId;
    if (id == null) return;
    clearOwnWatcher();
    try {
        await fetch(`/api/live/stop/${id}`, { method: 'POST' });
    } catch (err) {
        console.error('stopLiveLocation error', err);
    }
}

function clearOwnWatcher() {
    if (liveWatch !== null) {
        navigator.geolocation.clearWatch(liveWatch);
        liveWatch = null;
    }
    liveSessionId = null;
}

function handleGeoError(err) {
    if (err.code === err.PERMISSION_DENIED) {
        alert('Location permission denied. Enable it in your browser settings to share your location.');
    } else if (err.code === err.POSITION_UNAVAILABLE) {
        alert('Location unavailable right now. Please try again.');
    } else if (err.code === err.TIMEOUT) {
        alert('Location request timed out.');
    } else {
        alert('Could not get your location.');
    }
    if (liveWatch !== null && liveSessionId !== null) {
        stopLiveLocation(liveSessionId);
    }
}

async function loadActiveLiveSessions() {
    try {
        const res = await fetch(`/api/live/active/${groupChatId}`);
        if (!res.ok) return;
        const sessions = await res.json();
        sessions.forEach((s) => upsertLiveSession({
            eventType: 'LIVE_LOCATION_START',
            sessionId: s.sessionId,
            userId: s.userId,
            senderFirstName: s.senderFirstName,
            latitude: s.latitude,
            longitude: s.longitude,
            startTime: s.startTime,
            endTime: s.endTime
        }));
    } catch (err) {
        console.error('loadActiveLiveSessions error', err);
    }
}

function handleLiveEvent(evt) {
    if (evt.eventType === 'LIVE_LOCATION_STOP') {
        activeLiveSessions.delete(evt.sessionId);
        if (liveSessionId === evt.sessionId) clearOwnWatcher();
        renderLiveTray();
        removeChatMapMarker(evt.sessionId);
        return;
    }
    upsertLiveSession(evt);
}

function upsertLiveSession(evt) {
    const endTimeDate = evt.endTime ? new Date(evt.endTime) : null;
    const session = {
        sessionId: evt.sessionId,
        userId: evt.userId,
        senderFirstName: evt.senderFirstName,
        latitude: evt.latitude,
        longitude: evt.longitude,
        endTime: endTimeDate,
        mine: evt.userId === currentUserId
    };
    activeLiveSessions.set(evt.sessionId, session);
    renderLiveTray();
    updateChatMapMarker(session);
}

function renderLiveTray() {
    liveTray.innerHTML = '';
    if (activeLiveSessions.size === 0) {
        liveTray.style.display = 'none';
        return;
    }
    liveTray.style.display = 'flex';

    for (const s of activeLiveSessions.values()) {
        const pill = document.createElement('div');
        pill.className = 'live-pill';

        const dot = document.createElement('span');
        dot.className = 'live-dot';
        pill.appendChild(dot);

        const label = document.createElement('span');
        const remaining = formatRemaining(s.endTime);
        label.textContent = `${s.mine ? 'You' : s.senderFirstName} · live · ${remaining}`;
        pill.appendChild(label);

        if (s.mine) {
            const stopBtn = document.createElement('button');
            stopBtn.className = 'live-stop';
            stopBtn.textContent = 'Stop';
            stopBtn.addEventListener('click', () => stopLiveLocation(s.sessionId));
            pill.appendChild(stopBtn);
        }

        liveTray.appendChild(pill);
    }
}

function formatRemaining(endTime) {
    if (!endTime) return 'live';
    const ms = endTime.getTime() - Date.now();
    if (ms <= 0) return 'expired';
    const totalSec = Math.floor(ms / 1000);
    const h = Math.floor(totalSec / 3600);
    const m = Math.floor((totalSec % 3600) / 60);
    const s = totalSec % 60;
    if (h > 0) return `${h}h ${m}m left`;
    if (m > 0) return `${m}m ${s.toString().padStart(2, '0')}s left`;
    return `${s}s left`;
}

setInterval(() => {
    if (activeLiveSessions.size === 0) return;
    const now = Date.now();
    for (const [id, s] of activeLiveSessions) {
        if (s.endTime && s.endTime.getTime() <= now) {
            activeLiveSessions.delete(id);
            if (liveSessionId === id) clearOwnWatcher();
        }
    }
    renderLiveTray();
}, 1000);

window.addEventListener('beforeunload', () => {
    if (liveSessionId !== null) {
        const id = liveSessionId;
        navigator.sendBeacon?.(`/api/live/stop/${id}`);
    }
});

// ---------------- Chat Map Panel ----------------

let chatMap = null;
const chatMapMarkers = new Map(); // sessionId → L.marker

function loadLeaflet() {
    return new Promise((resolve) => {
        if (window.L) { resolve(); return; }
        const link = document.createElement('link');
        link.rel = 'stylesheet';
        link.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css';
        document.head.appendChild(link);
        const script = document.createElement('script');
        script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js';
        script.onload = resolve;
        document.head.appendChild(script);
    });
}

async function openChatMap() {
    const panel = document.getElementById('chatMapPanel');
    panel.classList.add('open');

    await loadLeaflet();

    if (!chatMap) {
        chatMap = L.map('chatMapEl', { zoomControl: true });
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            attribution: '© <a href="https://openstreetmap.org">OpenStreetMap</a>'
        }).addTo(chatMap);
    }

    // Leaflet needs the container to be visible before it can calculate its size
    setTimeout(() => {
        chatMap.invalidateSize();
        refreshChatMapMarkers();
    }, 50);
}

function closeChatMap() {
    document.getElementById('chatMapPanel').classList.remove('open');
}

function refreshChatMapMarkers() {
    if (!chatMap) return;

    chatMapMarkers.forEach(m => chatMap.removeLayer(m));
    chatMapMarkers.clear();

    const positions = [];
    for (const s of activeLiveSessions.values()) {
        if (s.latitude == null || s.longitude == null) continue;
        const marker = L.marker([s.latitude, s.longitude])
            .addTo(chatMap)
            .bindPopup(`<strong>${s.mine ? 'You' : s.senderFirstName}</strong>`);
        chatMapMarkers.set(s.sessionId, marker);
        positions.push([s.latitude, s.longitude]);
    }

    const emptyEl = document.getElementById('chatMapEmpty');
    if (positions.length === 0) {
        emptyEl.style.display = 'flex';
    } else {
        emptyEl.style.display = 'none';
        if (positions.length === 1) {
            chatMap.setView(positions[0], 15);
        } else {
            chatMap.fitBounds(L.latLngBounds(positions), { padding: [32, 32] });
        }
    }
}

function updateChatMapMarker(session) {
    if (!chatMap || !window.L) return;
    if (session.latitude == null || session.longitude == null) return;

    const existing = chatMapMarkers.get(session.sessionId);
    if (existing) {
        existing.setLatLng([session.latitude, session.longitude]);
    } else {
        const marker = L.marker([session.latitude, session.longitude])
            .addTo(chatMap)
            .bindPopup(`<strong>${session.mine ? 'You' : session.senderFirstName}</strong>`);
        chatMapMarkers.set(session.sessionId, marker);
        document.getElementById('chatMapEmpty').style.display = 'none';
    }
}

function removeChatMapMarker(sessionId) {
    if (!chatMap) return;
    const marker = chatMapMarkers.get(sessionId);
    if (marker) {
        chatMap.removeLayer(marker);
        chatMapMarkers.delete(sessionId);
    }
    if (chatMapMarkers.size === 0) {
        const emptyEl = document.getElementById('chatMapEmpty');
        if (emptyEl) emptyEl.style.display = 'flex';
    }
}

document.getElementById('closeChatMapBtn').addEventListener('click', closeChatMap);

// ---------------- Existing member management ----------------

const overlay = document.getElementById('addMemberOverlay');
const addMemberBtn = document.getElementById('addMemberBtn');

addMemberBtn.addEventListener('click', async () => {
    const infoRes = await fetch(`/api/chats/${groupChatId}/info`);
    if (infoRes.ok) {
        const info = await infoRes.json();
        if (!info.isDirect) {
            await loadAndShowMembers(groupChatId);
        } else {
            overlay.style.display = 'flex';
            loadUsers();
        }
    } else {
        overlay.style.display = 'flex';
        loadUsers();
    }
});

document.getElementById('closeAddMember').addEventListener('click', () => {
    overlay.style.display = 'none';
});

overlay.addEventListener('click', (e) => {
    if (e.target === overlay) overlay.style.display = 'none';
});

async function loadUsers() {
    try {
        // Get existing members of this chat
        const membersRes = await fetch(`/api/chats/${groupChatId}/members`);
        const existingMembers = membersRes.ok ? await membersRes.json() : [];
        const existingMemberIds = existingMembers.map(m => m.userId);

        // Get all users
        const res = await fetch('/api/chats/users');
        if (res.ok) {
            allUsers = await res.json();
            // Filter out current user and existing members
            allUsers = allUsers.filter(u =>
                u.userId !== currentUserId &&
                !existingMemberIds.includes(u.userId)
            );
            renderUsers(allUsers);
        }
    } catch (err) {
        console.error('Error loading users:', err);
    }
}

function renderUsers(users) {
    const list = document.getElementById('userList');
    list.innerHTML = '';
    users.forEach(user => {
        const li = document.createElement('li');
        li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px;';
        li.innerHTML = `
            <span>
                <strong>${user.firstName} ${user.lastName}</strong>
                <small style="color:var(--color-muted); margin-left:8px;">${user.email}</small>
            </span>
            <button style="background:var(--color-accent); color:var(--color-bg); border:none; border-radius:20px; padding:4px 14px; cursor:pointer; font-size:0.85rem;">Add</button>
        `;
        li.querySelector('button').addEventListener('click', () => addMember(user.userId, li));
        list.appendChild(li);
    });
}

document.getElementById('memberSearchInput').addEventListener('input', function () {
    const q = this.value.toLowerCase();
    renderUsers(allUsers.filter(u => u.email.toLowerCase().includes(q)));
});

async function addMember(userId, listItem) {
    try {
        const res = await fetch(`/api/chats/${groupChatId}/members`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId })
        });

        if (res.ok) {
            const data = await res.json();
            allUsers = allUsers.filter(u => u.userId !== userId);
            listItem.remove();

            if (data.groupChatCreated) {
                newGroupChatId = data.newGroupChatId;
                overlay.style.display = 'none';
                document.getElementById('groupTitleInput').value = '';
                setGroupTitleOverlay.style.display = 'flex';
            }
        } else if (res.status === 409) {
            allUsers = allUsers.filter(u => u.userId !== userId);
            listItem.remove();
        } else {
            console.error('Failed to add member:', res.status);
        }
    } catch (err) {
        console.error('Error adding member:', err);
    }
}

document.getElementById('sendBtn').addEventListener('click', sendMessage);
document.getElementById('messageInput').addEventListener('keypress', e => {
    if (e.key === 'Enter') sendMessage();
});

// -------------------- Report Message --------------------

const reportOverlay = document.getElementById('reportOverlay');
const setGroupTitleOverlay = document.getElementById('setGroupTitleOverlay');
const chatMembersModal = document.getElementById('chatMembersModal');
let reportingMessageId = null;
let contextMenu = null;

document.getElementById('messageList').addEventListener('contextmenu', (e) => {
    e.preventDefault();
    const wrapper = e.target.closest('.message-wrapper');
    if (!wrapper) return;

    const senderId = parseInt(wrapper.dataset.senderId);
    if (senderId === currentUserId) return;

    removeContextMenu();

    const menu = document.createElement('div');
    menu.className = 'context-menu';
    menu.style.top = e.clientY + 'px';
    menu.style.left = e.clientX + 'px';

    const reportBtn = document.createElement('button');
    reportBtn.textContent = 'Report';
    reportBtn.addEventListener('click', () => {
        reportingMessageId = wrapper.dataset.messageId;
        reportOverlay.style.display = 'flex';
        removeContextMenu();
    });

    menu.appendChild(reportBtn);
    document.body.appendChild(menu);
    contextMenu = menu;
});

document.addEventListener('click', () => {
    removeContextMenu();
});

function removeContextMenu() {
    if (contextMenu) {
        contextMenu.remove();
        contextMenu = null;
    }
}

document.getElementById('closeReportModal').addEventListener('click', () => {
    reportOverlay.style.display = 'none';
    reportingMessageId = null;
});

document.getElementById('cancelReportBtn').addEventListener('click', () => {
    reportOverlay.style.display = 'none';
    reportingMessageId = null;
});

reportOverlay.addEventListener('click', (e) => {
    if (e.target === reportOverlay) {
        reportOverlay.style.display = 'none';
        reportingMessageId = null;
    }
});

document.getElementById('submitReportBtn').addEventListener('click', async () => {
    const description = document.getElementById('reportDescription').value.trim();
    if (!description) {
        alert('Please provide a description of the issue.');
        return;
    }
    if (!reportingMessageId) return;

    try {
        const res = await fetch(`/api/chats/${groupChatId}/report`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                messageId: parseInt(reportingMessageId),
                description
            })
        });

        if (res.status === 201) {
            alert('Thank you for your report. Our team will review it.');
            reportOverlay.style.display = 'none';
            document.getElementById('reportDescription').value = '';
            reportingMessageId = null;
        } else {
            alert('Failed to submit report.');
        }
    } catch (err) {
        console.error('Report error', err);
        alert('Failed to submit report.');
    }
});

// Set Group Title Modal handlers
setGroupTitleOverlay.addEventListener('click', (e) => {
    if (e.target === setGroupTitleOverlay) {
        e.preventDefault();
    }
});

document.getElementById('submitGroupTitleBtn').addEventListener('click', async () => {
    const title = document.getElementById('groupTitleInput').value.trim();
    if (!title) {
        alert('Please enter a title for the group chat.');
        return;
    }

    try {
        const chatId = newGroupChatId || groupChatId;
        const res = await fetch(`/api/chats/${chatId}/title`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title })
        });

        if (res.ok) {
            setGroupTitleOverlay.style.display = 'none';
            if (newGroupChatId) {
                window.location.href = `/chat/${newGroupChatId}`;
            } else {
                document.querySelector('.chat-title').textContent = title;
            }
        } else {
            alert('Failed to set group chat title.');
        }
    } catch (err) {
        console.error('Error setting group title:', err);
        alert('Failed to set group chat title.');
    }
});

document.getElementById('groupTitleInput').addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        document.getElementById('submitGroupTitleBtn').click();
    }
});

// Members modal handlers
async function loadAndShowMembers(chatId) {
    try {
        const res = await fetch(`/api/chats/${chatId}/members`);
        if (res.ok) {
            const members = await res.json();
            console.log('Loaded members:', members);
            console.log('Current user ID:', currentUserId);
            const currentUserIsAdmin = members.some(m => m.userId === currentUserId && m.isAdmin);
            console.log('Current user is admin:', currentUserIsAdmin);

            const membersList = document.getElementById('chatMembersList');
            membersList.innerHTML = '';
            members.forEach(member => {
                const li = document.createElement('li');
                li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px;';
                const canRemove = currentUserIsAdmin && member.userId !== currentUserId && !member.isAdmin;
                console.log('Member:', member.firstName, 'canRemove:', canRemove, 'isAdmin:', member.isAdmin);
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
                    console.log('Setting up remove button for user:', removeBtn.dataset.userId);
                    removeBtn.addEventListener('click', (e) => {
                        e.preventDefault();
                        e.stopPropagation();
                        const userIdToRemove = removeBtn.dataset.userId;
                        console.log('Remove button clicked for user:', userIdToRemove);
                        pendingRemovalChatId = chatId;
                        pendingRemovalUserId = userIdToRemove;
                        pendingRemovalListItem = li;
                        document.getElementById('confirmRemoveModal').style.display = 'flex';
                    });
                } else {
                    console.log('No remove button found for member:', member.userId);
                }
            });
            if (chatMembersModal) {
                chatMembersModal.style.display = 'flex';
            }
        } else {
            console.error('Failed to load members:', res.status);
        }
    } catch (err) {
        console.error('Error loading members:', err);
    }
}

async function removeMemberFromChat(chatId, userIdToRemove, listItem) {
    console.log('Removing member:', userIdToRemove, 'from chat:', chatId);
    try {
        const res = await fetch(`/api/chats/${chatId}/members/${userIdToRemove}`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json' }
        });

        console.log('Remove response status:', res.status);

        if (res.ok) {
            console.log('Member removed successfully');
            listItem.remove();
            alert('Member removed');
        } else if (res.status === 403) {
            console.error('Permission denied');
            alert('You do not have permission to remove members');
        } else {
            console.error('Remove failed with status:', res.status);
            const text = await res.text();
            console.error('Response text:', text);
            alert('Failed to remove member: ' + res.status);
        }
    } catch (err) {
        console.error('Error removing member:', err);
        alert('Error removing member: ' + err.message);
    }
}

document.getElementById('closeChatMembers').addEventListener('click', () => {
    if (chatMembersModal) {
        chatMembersModal.style.display = 'none';
    }
});

document.getElementById('closeChatMembersBtn').addEventListener('click', () => {
    if (chatMembersModal) {
        chatMembersModal.style.display = 'none';
    }
});

if (chatMembersModal) {
    chatMembersModal.addEventListener('click', (e) => {
        if (e.target === chatMembersModal) {
            chatMembersModal.style.display = 'none';
        }
    });
}

// Add members functionality
const addMembersModal = document.getElementById('addMembersModal');
let currentChatMembersSet = new Set();
let allUsersForChat = [];

document.getElementById('addMembersBtn').addEventListener('click', async () => {
    if (chatMembersModal) {
        chatMembersModal.style.display = 'none';
    }
    await loadAndShowAddMembersModal(groupChatId);
});

async function loadAndShowAddMembersModal(chatId) {
    try {
        const memberRes = await fetch(`/api/chats/${chatId}/members`);
        if (!memberRes.ok) return;
        const members = await memberRes.json();
        currentChatMembersSet = new Set(members.map(m => m.userId));

        const usersRes = await fetch('/api/chats/users');
        if (!usersRes.ok) return;
        allUsersForChat = await usersRes.json();

        renderAvailableUsersForChat();
        if (addMembersModal) {
            addMembersModal.style.display = 'flex';
        }
    } catch (err) {
        console.error('Error loading users:', err);
    }
}

function renderAvailableUsersForChat(filter = '') {
    const userList = document.getElementById('addMembersList');
    userList.innerHTML = '';

    const availableUsers = allUsersForChat.filter(user =>
        !currentChatMembersSet.has(user.userId) &&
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
        li.style.cssText = 'display:flex; justify-content:space-between; align-items:center; background:var(--color-bg); border-radius:12px; padding:10px 14px;';
        li.innerHTML = `
            <span>
                <strong>${user.firstName} ${user.lastName}</strong>
                <small style="color:var(--color-muted); margin-left:8px;">${user.email}</small>
            </span>
            <button style="background:none; border:none; color:var(--color-accent); cursor:pointer; font-size:1.2rem; padding:4px;">+</button>
        `;
        li.addEventListener('click', async () => {
            await addMemberToChatFromModal(groupChatId, user.userId);
            currentChatMembersSet.add(user.userId);
            renderAvailableUsersForChat(document.getElementById('addMemberSearchInput').value);
        });
        userList.appendChild(li);
    });
}

async function addMemberToChatFromModal(chatId, userId) {
    try {
        const res = await fetch(`/api/chats/${chatId}/members`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId })
        });

        if (res.ok) {
            renderAvailableUsersForChat(document.getElementById('addMemberSearchInput').value);
        } else if (res.status === 409) {
            console.error('User is already a member of this chat');
            renderAvailableUsersForChat(document.getElementById('addMemberSearchInput').value);
        } else {
            console.error('Failed to add member, status:', res.status);
        }
    } catch (err) {
        console.error('Error adding member:', err);
    }
}

const addMemberSearchInput = document.getElementById('addMemberSearchInput');
if (addMemberSearchInput) {
    addMemberSearchInput.addEventListener('input', (e) => {
        renderAvailableUsersForChat(e.target.value);
    });
}

document.getElementById('closeAddMembersModal').addEventListener('click', () => {
    if (addMembersModal) {
        addMembersModal.style.display = 'none';
    }
    document.getElementById('addMemberSearchInput').value = '';
});

document.getElementById('cancelAddMembersBtn').addEventListener('click', () => {
    if (addMembersModal) {
        addMembersModal.style.display = 'none';
    }
    document.getElementById('addMemberSearchInput').value = '';
});

if (addMembersModal) {
    addMembersModal.addEventListener('click', (e) => {
        if (e.target === addMembersModal) {
            addMembersModal.style.display = 'none';
            document.getElementById('addMemberSearchInput').value = '';
        }
    });
}

// Confirmation modal handlers
document.getElementById('closeConfirmRemoveModal').addEventListener('click', () => {
    document.getElementById('confirmRemoveModal').style.display = 'none';
    pendingRemovalChatId = null;
    pendingRemovalUserId = null;
    pendingRemovalListItem = null;
});

document.getElementById('cancelRemoveBtn').addEventListener('click', () => {
    document.getElementById('confirmRemoveModal').style.display = 'none';
    pendingRemovalChatId = null;
    pendingRemovalUserId = null;
    pendingRemovalListItem = null;
});

document.getElementById('confirmRemoveBtn').addEventListener('click', async () => {
    document.getElementById('confirmRemoveModal').style.display = 'none';
    if (pendingRemovalChatId && pendingRemovalUserId && pendingRemovalListItem) {
        await removeMemberFromChat(pendingRemovalChatId, pendingRemovalUserId, pendingRemovalListItem);
        pendingRemovalChatId = null;
        pendingRemovalUserId = null;
        pendingRemovalListItem = null;
    }
});

const confirmRemoveModal = document.getElementById('confirmRemoveModal');
if (confirmRemoveModal) {
    confirmRemoveModal.addEventListener('click', (e) => {
        if (e.target === confirmRemoveModal) {
            confirmRemoveModal.style.display = 'none';
            pendingRemovalChatId = null;
            pendingRemovalUserId = null;
            pendingRemovalListItem = null;
        }
    });
}

document.addEventListener('DOMContentLoaded', () => {
    scrollToBottom();
    connect();
});
