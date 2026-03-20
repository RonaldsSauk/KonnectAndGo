const createChatModal = new bootstrap.Modal(document.getElementById('createChatModal'));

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
        const tbody = document.querySelector('#chatTable tbody');
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${chat.groupChatId}</td>
            <td>${chat.groupTitle}</td>
            <td><a class="btn btn-sm btn-primary" href="/chat/${chat.groupChatId}">
                <i class="bi bi-chat-dots"></i> Open Chat
            </a></td>
        `;
        tbody.appendChild(tr);
        titleInput.value = '';
        createChatModal.hide();
    } else {
        alert('Failed to create chat');
    }
});
