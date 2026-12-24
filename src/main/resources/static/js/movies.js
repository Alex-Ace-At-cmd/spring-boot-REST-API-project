const API_CURRENT_USER = '/api/user/current';
const API_MOVIES = '/api/movies';

let currentUserRoles = [];

document.addEventListener('DOMContentLoaded', async () => {
    await loadCurrentUser();
    await loadMovies();

    const addForm = document.getElementById('addMovieForm');
    if (addForm) addForm.addEventListener('submit', handleAddMovie);

    const editForm = document.getElementById('editMovieForm');
    if (editForm) editForm.addEventListener('submit', handleEditMovie);
});

// 1. Загрузка профиля текущего пользователя
async function loadCurrentUser() {
    const response = await fetch(API_CURRENT_USER);
    if (!response.ok) return;

    const user = await response.json();
    currentUserRoles = user.roles.map(r => r.role);
    const rolesText = currentUserRoles.map(r => r.replace('ROLE_', '')).join(', ');

    // Заполняем шапку (навбар), если элемент есть на странице
    const navbarInfo = document.getElementById('navbarUserInfo');
    if (navbarInfo) {
        navbarInfo.innerHTML = `<strong>${user.email}</strong> with roles: ${rolesText}`;
    }

    // Заполняем таблицу профиля, если она есть на странице
    const userTbody = document.getElementById('currentUserTableBody');
    if (userTbody) {
        userTbody.innerHTML = `
            <tr>
                <td>${user.id}</td>
                <td>${user.username}</td>
                <td>${user.email}</td>
                <td>${rolesText}</td>
            </tr>
        `;
    }
}

// 2. Загрузка списка фильмов
async function loadMovies() {
    const tbody = document.getElementById('moviesTableBody');
    if (!tbody) return;

    const response = await fetch(API_MOVIES);
    const movies = await response.json();

    // Проверяем, админ ли пользователь (чтобы показывать или скрывать кнопки Edit/Delete)
    const isAdmin = currentUserRoles.includes('ROLE_ADMIN');

    tbody.innerHTML = movies.map(movie => `
        <tr>
            <td>${movie.id}</td>
            <td>${movie.title}</td>
            <td>${movie.director}</td>
            <td>${movie.year}</td>
            <td>
                ${isAdmin ? `
                    <button class="btn btn-info btn-sm" onclick="openEditMovieModal(${movie.id})">Edit</button>
                    <button class="btn btn-danger btn-sm" onclick="deleteMovie(${movie.id})">Delete</button>
                ` : '<span class="text-muted">View only</span>'}
            </td>
        </tr>
    `).join('');
}

// 3. Добавление фильма (POST)
async function handleAddMovie(event) {
    event.preventDefault();
    const errorBox = document.getElementById('movieAddErrors');
    errorBox.innerHTML = '';

    const newMovie = {
        title: document.getElementById('movieTitle').value,
        director: document.getElementById('movieDirector').value,
        year: Number(document.getElementById('movieYear').value)
    };

    const response = await fetch(API_MOVIES, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(newMovie)
    });

    if (response.ok) {
        document.getElementById('addMovieForm').reset();
        await loadMovies();
    } else {
        const errors = await response.json();
        errorBox.innerHTML = errors.join('<br>');
    }
}

// 4. Открытие модалки редактирования фильма
async function openEditMovieModal(id) {
    document.getElementById('movieEditErrors').innerHTML = '';
    const response = await fetch(`${API_MOVIES}/${id}`);
    const movie = await response.json();

    document.getElementById('editMovieId').value = movie.id;
    document.getElementById('editMovieTitle').value = movie.title;
    document.getElementById('editMovieDirector').value = movie.director;
    document.getElementById('editMovieYear').value = movie.year;

    new bootstrap.Modal(document.getElementById('editMovieModal')).show();
}

// 5. Сохранение изменений фильма (PUT)
async function handleEditMovie(event) {
    event.preventDefault();
    const id = document.getElementById('editMovieId').value;
    const errorBox = document.getElementById('movieEditErrors');
    errorBox.innerHTML = '';

    const updatedMovie = {
        id: Number(id),
        title: document.getElementById('editMovieTitle').value,
        director: document.getElementById('editMovieDirector').value,
        year: Number(document.getElementById('editMovieYear').value)
    };

    const response = await fetch(`${API_MOVIES}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(updatedMovie)
    });

    if (response.ok) {
        bootstrap.Modal.getInstance(document.getElementById('editMovieModal')).hide();
        await loadMovies();
    } else {
        const errors = await response.json();
        errorBox.innerHTML = errors.join('<br>');
    }
}

// 6. Удаление фильма (DELETE)
async function deleteMovie(id) {
    if (!confirm('Delete this movie?')) return;

    const response = await fetch(`${API_MOVIES}/${id}`, {
        method: 'DELETE'
    });

    if (response.ok) {
        await loadMovies();
    }
}

