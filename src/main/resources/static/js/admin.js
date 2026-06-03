document.addEventListener('change', (e) => {
    const select = e.target.closest('.role-select');
    if (select) submitRoleForm(select);
});

function submitRoleForm(select) {
    const newRole = select.value;
    if (!newRole) return;

    const form = select.closest('form');
    const userId = form.getAttribute('data-user-id');
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;

    fetch('/admin/users/' + userId + '/role/' + newRole, {
        method: 'POST',
        headers: {
            [header]: token
        }
    })
    .then(response => {
        if (response.ok || response.status === 302) {
            window.location.reload();
        } else {
            alert('Failed to update role');
        }
    })
    .catch(error => {
        alert('Error updating role: ' + error);
    });
}
