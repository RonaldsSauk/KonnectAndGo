const dataEl = document.getElementById('groupChatData');
const groupChatId = dataEl.dataset.groupChatId;
const currentUserId = parseInt(dataEl.dataset.currentUserId);

let stompClient = null;
let allUsers = [];

function connect() {
    const socket = new SockJS('/gs-guide-websocket');
    stompClient = Stomp.over(socket);
    stompClient.connect({}, function () {
        stompClient.subscribe(`/topic/chat/${groupChatId}`, function (frame) {
            showMessage(JSON.parse(frame.body));
        });
        scrollToBottom();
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

    if (!isMine) {
        const sender = document.createElement('span');
        sender.className = 'message-sender';
        sender.textContent = msg.senderFirstName;
        wrapper.appendChild(sender);
    }

    const bubble = document.createElement('div');
    bubble.className = 'message-bubble';

    const text = document.createElement('span');
    text.textContent = msg.content;
    bubble.appendChild(text);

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

const overlay = document.getElementById('addMemberOverlay');

document.getElementById('addMemberBtn').addEventListener('click', () => {
    overlay.style.display = 'flex';
    loadUsers();
});

document.getElementById('closeAddMember').addEventListener('click', () => {
    overlay.style.display = 'none';
});

overlay.addEventListener('click', (e) => {
    if (e.target === overlay) overlay.style.display = 'none';
});

async function loadUsers() {
    const res = await fetch('/api/chats/users');
    if (res.ok) {
        allUsers = await res.json();
        renderUsers(allUsers);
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
        li.querySelector('button').addEventListener('click', () => addMember(user.userId));
        list.appendChild(li);
    });
}

document.getElementById('memberSearchInput').addEventListener('input', function () {
    const q = this.value.toLowerCase();
    renderUsers(allUsers.filter(u => u.email.toLowerCase().includes(q)));
});

async function addMember(userId) {
    const res = await fetch(`/api/chats/${groupChatId}/members`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ userId })
    });
    if (res.status === 201) {
        alert('Member added!');
    } else if (res.status === 409) {
        alert('Already a member.');
    } else {
        alert('Failed to add member.');
    }
}

document.getElementById('sendBtn').addEventListener('click', sendMessage);
document.getElementById('messageInput').addEventListener('keypress', e => {
    if (e.key === 'Enter') sendMessage();
});

document.addEventListener('DOMContentLoaded', () => {
    scrollToBottom();
    connect();
});
