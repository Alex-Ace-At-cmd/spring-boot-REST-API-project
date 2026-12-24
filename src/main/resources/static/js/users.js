const API_USERS = '/api/admin/users';
const API_ROLES = '/api/admin/roles';

let allRoles = []; // Кэшируем список ролей

// Запуск при загрузке страницы
document.addEventListener('DOMContentLoaded', async () => {
    await loadRoles();
    await loadUsers();

    document.getElementById('addUserForm').addEventListener('submit', handleAddUser);
    document.getElementById('editUserForm').addEventListener('submit', handleEditUser);
});

// 1. Загрузка всех ролей и отрисовка чекбоксов в форме добавления
async function loadRoles() {
    const response = await fetch(API_ROLES);
    allRoles = await response.json();

    const addContainer = document.getElementById('addRolesContainer');
    addContainer.innerHTML = allRoles.map(role => `
        <div class="form-check">
            <input class="form-check-input" type="checkbox" value="${role.id}" id="addRole_${role.id}">
            <label class="form-check-label" for="addRole_${role.id}">${role.role}</label>
        </div>
    `).join('');
}

// 2. Загрузка всех пользователей и заполнение таблицы
async function loadUsers() {
    const response = await fetch(API_USERS);
    const users = await response.json();

    const tbody = document.getElementById('usersTableBody');
    tbody.innerHTML = users.map(user => {
        const rolesText = user.roles.map(r => r.role.replace('ROLE_', '')).join(', ');
        return `
            <tr>
                <td>${user.id}</td>
                <td>${user.username}</td>
                <td>${user.email}</td>
                <td>${rolesText}</td>
                <td>
                    <button class="btn btn-info btn-sm" onclick="openEditModal(${user.id})">Edit</button>
                    <button class="btn btn-danger btn-sm" onclick="deleteUser(${user.id})">Delete</button>
                </td>
            </tr>
        `;
    }).join('');
}

// 3. Добавление нового пользователя (POST)
async function handleAddUser(event) {
    event.preventDefault(); // Отменяем стандартную перезагрузку страницы!
    const errorBox = document.getElementById('addErrors');
    errorBox.innerHTML = '';

    const selectedRoleIds = Array.from(document.querySelectorAll('#addRolesContainer input:checked'))
        .map(cb => Number(cb.value));

    const newUser = {
        username: document.getElementById('addUsername').value,
        email: document.getElementById('addEmail').value,
        password: document.getElementById('addPassword').value,
        selectedRoleIds: selectedRoleIds
    };

    const response = await fetch(API_USERS, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(newUser)
    });

    if (response.ok) {
        document.getElementById('addUserForm').reset();
        await loadUsers(); // Обновляем таблицу без перезагрузки
    } else {
        const errors = await response.json();
        errorBox.innerHTML = errors.join('<br>');
    }
}

// 4. Открытие модального окна редактирования и загрузка данных юзера (GET /{id})
async function openEditModal(id) {
    document.getElementById('editErrors').innerHTML = '';
    const response = await fetch(`${API_USERS}/${id}`);
    const user = await response.json();

    document.getElementById('editId').value = user.id;
    document.getElementById('editUsername').value = user.username;
    document.getElementById('editEmail').value = user.email;
    document.getElementById('editPassword').value = '';

    const userRoleIds = user.roles.map(r => r.id);
    const editContainer = document.getElementById('editRolesContainer');
    editContainer.innerHTML = allRoles.map(role => `
        <div class="form-check">
            <input class="form-check-input" type="checkbox" value="${role.id}" 
                   id="editRole_${role.id}" ${userRoleIds.includes(role.id) ? 'checked' : ''}>
            <label class="form-check-label" for="editRole_${role.id}">${role.role}</label>
        </div>
    `).join('');

    // Открываем модалку Bootstrap 5
    const modal = new bootstrap.Modal(document.getElementById('editUserModal'));
    modal.show();
}

// 5. Сохранение изменений пользователя (PUT /{id})
async function handleEditUser(event) {
    event.preventDefault();
    const id = document.getElementById('editId').value;
    const errorBox = document.getElementById('editErrors');
    errorBox.innerHTML = '';

    const selectedRoleIds = Array.from(document.querySelectorAll('#editRolesContainer input:checked'))
        .map(cb => Number(cb.value));

    const updatedUser = {
        id: Number(id),
        username: document.getElementById('editUsername').value,
        email: document.getElementById('editEmail').value,
        password: document.getElementById('editPassword').value,
        selectedRoleIds: selectedRoleIds
    };

    const response = await fetch(`${API_USERS}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(updatedUser)
    });

    if (response.ok) {
        // Закрываем модалку
        const modalEl = document.getElementById('editUserModal');
        bootstrap.Modal.getInstance(modalEl).hide();
        await loadUsers(); // Обновляем таблицу без перезагрузки
    } else {
        const errors = await response.json();
        errorBox.innerHTML = errors.join('<br>');
    }
}

// 6. Удаление пользователя (DELETE /{id})
async function deleteUser(id) {
    if (!confirm('Are you sure you want to delete this user?')) return;

    const response = await fetch(`${API_USERS}/${id}`, {
        method: 'DELETE'
    });

    if (response.ok) {
        await loadUsers(); // Обновляем таблицу без перезагрузки
    }
}
