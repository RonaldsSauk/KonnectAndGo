// Footer unread indicator - loads on all pages to show unread message dot
// Use global scope if not already defined (chats.js might define these first)
window.stompClient = window.stompClient || null;
window.unreadCounts = window.unreadCounts || new Map();

function connectWebSocket() {
    // Skip if already connecting or connected
    if (window.stompClient && window.stompClient.connected) return;

    const socket = new SockJS('/gs-guide-websocket');
    window.stompClient = Stomp.over(socket);
    window.stompClient.connect({}, () => {
        window.stompClient.subscribe('/user/queue/unread-count', (message) => {
            try {
                const unreadDto = JSON.parse(message.body);
                window.unreadCounts.set(unreadDto.groupChatId, unreadDto.unreadCount);
                updateFooterUnreadIndicator();
            } catch (e) {
                // Ignore parse errors
            }
        });
        loadUnreadCounts();
    }, () => {
        setTimeout(connectWebSocket, 5000);
    });
}

async function loadUnreadCounts() {
    try {
        const response = await fetch('/api/chats/unread-counts');
        if (response.ok) {
            const unreadList = await response.json();
            unreadList.forEach(item => {
                window.unreadCounts.set(item.groupChatId, item.unreadCount);
            });
            updateFooterUnreadIndicator();
        }
    } catch (err) {
        // Silent fail
    }
}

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

document.addEventListener('DOMContentLoaded', () => {
    connectWebSocket();
});
