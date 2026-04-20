const modal = document.getElementById('createChatModal');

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
        li.innerHTML = `
            <a class="chat-list-item" href="/chat/${chat.groupChatId}">
                <span class="chat-list-icon">💬</span>
                <span>${chat.groupTitle}</span>
            </a>
        `;
        document.getElementById('chatList').appendChild(li);
        closeModal();
    } else {
        alert('Failed to create chat');
    }
});
