fetch('/notifications/count')
    .then(response => response.json())
    .then(count => {
        const badge = document.getElementById('notif-badge');
        if (count > 0) {
            badge.textContent = count;
            badge.style.display = 'inline-block';
        }
    })
    .catch(error => console.log('Could not load notification count'));
