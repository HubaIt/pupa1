const API = '/api';
let token = localStorage.getItem('token');
let user  = null;
let registerMode = false;

const app     = document.getElementById('app');
const msgEl   = document.getElementById('msg');
const authArea= document.getElementById('auth-area');
const authBox = document.getElementById('auth-box');

const CAT_ICONS = { KNITTING: '🧶', ORIGAMI: '📄', DRAWING: '🎨' };

/* ── утилиты ── */
function headers() {
    const h = { 'Content-Type': 'application/json' };
    if (token) h.Authorization = 'Bearer ' + token;
    return h;
}

async function api(path, opts = {}) {
    const res = await fetch(API + path, { ...opts, headers: { ...headers(), ...opts.headers } });
    if (res.status === 204) return null;
    const data = await res.json().catch(() => ({}));
    if (!res.ok) throw new Error(data.message || data.error || 'Ошибка');
    return data;
}

function esc(s) {
    return String(s ?? '').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}

function setMsg(t, ok) {
    msgEl.textContent = t || '';
    msgEl.style.color = ok ? '#060' : '#c00';
}

/* ── шапка: auth ── */
function renderAuth() {
    if (!user) {
        authArea.innerHTML = '<button id="btn-login" style="background:#e03030;color:#fff;border:none;border-radius:5px;padding:.35rem .8rem;font-size:.9rem">Войти</button>';
        document.getElementById('btn-login').onclick = () => authBox.classList.remove('hidden');
        return;
    }
    authArea.innerHTML = `
        <button id="btn-profile">${esc(user.displayName)}</button>
        <button id="btn-logout" style="background:none;border:1px solid #ccc;border-radius:5px;padding:.3rem .65rem;font-size:.85rem">Выйти</button>`;
    document.getElementById('btn-profile').onclick = () => { location.hash = '#/profile'; };
    document.getElementById('btn-logout').onclick  = () => {
        token = null; user = null; localStorage.removeItem('token');
        authBox.classList.add('hidden');
        renderAuth(); route();
    };
}

async function loadMe() {
    if (!token) { user = null; return; }
    try { user = await api('/auth/me'); }
    catch { token = null; localStorage.removeItem('token'); user = null; }
}

/* ── страницы ── */
async function showHome() {
    const data = await api('/home');
    let html = '<h1 style="margin-bottom:.75rem">Категории</h1><div class="category-grid">';
    for (const c of data.categories) {
        const icon = CAT_ICONS[c.code] || '📚';
        html += `<div class="category-card" data-cat="${esc(c.code)}">
            <div class="cat-icon">${icon}</div>
            <h2>${esc(c.name)}</h2>
            <p style="margin:.3rem 0 0;color:#888;font-size:.82rem">${esc(c.description || '')}</p>
        </div>`;
    }
    html += '</div>';
    app.innerHTML = html;
    app.querySelectorAll('[data-cat]').forEach(el =>
        el.onclick = () => location.hash = '#/category/' + el.dataset.cat);
}

async function showCategory(code) {
    const [cat, page] = await Promise.all([
        api('/categories/' + code),
        api('/categories/' + code + '/lessons?page=0&size=50')
    ]);
    const icon = CAT_ICONS[code] || '📚';
    let html = `<p class="back"><a href="#/">← На главную</a></p>
        <h1>${icon} ${esc(cat.name)}</h1>`;
    if (!page.content.length) {
        html += '<div class="empty-state"><div class="icon">📭</div><p>Уроков пока нет</p></div>';
    }
    for (const l of page.content) {
        html += `<article class="card" data-id="${l.id}">
            <h3>${esc(l.title)}</h3>
            <p>${esc(l.productName)}</p>
        </article>`;
    }
    app.innerHTML = html;
    app.querySelectorAll('[data-id]').forEach(el =>
        el.onclick = () => location.hash = '#/lesson/' + el.dataset.id);
}

async function showLesson(id) {
    const l = await api('/lessons/' + id);

    // Проверяем, в избранном ли урок
    let isFav = false;
    if (user) {
        try {
            const favs = await api('/favorites');
            isFav = favs.some(f => f.lesson.id === Number(id));
        } catch { /* ignore */ }
    }

    const favBtn = user
        ? `<button class="fav-btn ${isFav ? 'remove' : 'add'}" id="fav-btn">
               ${isFav ? '★ Убрать из избранного' : '☆ В избранное'}
           </button>`
        : `<p style="color:#888;font-size:.875rem">
               <a href="#" id="login-to-fav" style="color:#e03030">Войдите</a>, чтобы добавить в избранное
           </p>`;

    app.innerHTML = `
        <p class="back"><a href="#/category/${esc(l.categoryCode)}">← ${esc(l.categoryName)}</a></p>
        <h1 style="margin-bottom:.25rem">${esc(l.title)}</h1>
        <p class="lesson-meta">${esc(l.productName)}</p>
        <div class="video-wrap">
            <iframe
                src="${esc(l.embedUrl)}"
                allowfullscreen
                allow="autoplay; encrypted-media; picture-in-picture"
                referrerpolicy="no-referrer">
            </iframe>
        </div>
        ${favBtn}
    `;

    document.getElementById('login-to-fav')?.addEventListener('click', e => {
        e.preventDefault();
        authBox.classList.remove('hidden');
    });

    document.getElementById('fav-btn')?.addEventListener('click', async function() {
        try {
            if (isFav) {
                await api('/favorites/' + id, { method: 'DELETE' });
                isFav = false;
                this.textContent = '☆ В избранное';
                this.className = 'fav-btn add';
                setMsg('Удалено из избранного', true);
            } else {
                await api('/favorites', { method: 'POST', body: JSON.stringify({ lessonId: Number(id) }) });
                isFav = true;
                this.textContent = '★ Убрать из избранного';
                this.className = 'fav-btn remove';
                setMsg('Добавлено в избранное ★', true);
            }
        } catch (e) { setMsg(e.message); }
    });
}

async function showSearch(q) {
    if (!q) return;
    app.innerHTML = `<p style="color:#888">Ищем «${esc(q)}»…</p>`;
    try {
        const page = await api('/lessons/search?product=' + encodeURIComponent(q) + '&size=50');
        let html = `<h1>Результаты <span class="search-badge">${page.totalElements ?? page.content.length}</span></h1>
            <p style="color:#888;font-size:.875rem;margin-top:-.25rem">по запросу «${esc(q)}»</p>`;
        if (!page.content.length) {
            html += `<div class="empty-state">
                <div class="icon">🔍</div>
                <p>Ничего не найдено</p>
                <p class="hint">Попробуйте «шапка», «журавлик» или «портрет»</p>
            </div>`;
        }
        for (const l of page.content) {
            html += `<article class="card" data-id="${l.id}">
                <h3>${esc(l.title)}</h3>
                <p>${esc(l.productName)} · ${esc(l.categoryName)}</p>
            </article>`;
        }
        app.innerHTML = html;
        app.querySelectorAll('[data-id]').forEach(el =>
            el.onclick = () => location.hash = '#/lesson/' + el.dataset.id);
    } catch (e) {
        app.innerHTML = `<p style="color:#c00">Ошибка поиска: ${esc(e.message)}</p>`;
    }
}

async function showProfile() {
    if (!user) {
        app.innerHTML = `<div class="empty-state">
            <div class="icon">👤</div>
            <p>Войдите, чтобы открыть личный кабинет</p>
            <button class="btn-login-prompt" id="profile-login">Войти</button>
        </div>`;
        document.getElementById('profile-login').onclick = () => authBox.classList.remove('hidden');
        return;
    }

    app.innerHTML = `<p style="color:#888">Загружаем избранное…</p>`;

    let favs = [];
    try { favs = await api('/favorites'); } catch { /* ignore */ }

    const initials = (user.displayName || user.email).slice(0, 1).toUpperCase();

    let html = `
        <div class="profile-header">
            <div class="avatar">${esc(initials)}</div>
            <div class="profile-info">
                <h2>${esc(user.displayName || '—')}</h2>
                <p>${esc(user.email)}</p>
            </div>
        </div>
        <div class="section-title">★ Избранные уроки</div>
    `;

    if (!favs.length) {
        html += `<div class="empty-state">
            <div class="icon">📭</div>
            <p>Список избранного пуст</p>
            <p class="hint">Откройте любой урок и нажмите «☆ В избранное»</p>
        </div>`;
    } else {
        for (const f of favs) {
            const l = f.lesson;
            const icon = CAT_ICONS[l.categoryCode] || '📚';
            html += `<div class="fav-card">
                <div class="fav-card-info" data-id="${l.id}">
                    <h4>${esc(l.title)}</h4>
                    <p>${icon} ${esc(l.categoryName)} · ${esc(l.productName)}</p>
                </div>
                <button class="fav-card-remove" data-lesson-id="${l.id}">✕ Удалить</button>
            </div>`;
        }
    }

    app.innerHTML = html;

    app.querySelectorAll('.fav-card-info[data-id]').forEach(el =>
        el.onclick = () => location.hash = '#/lesson/' + el.dataset.id);

    app.querySelectorAll('.fav-card-remove').forEach(btn => {
        btn.onclick = async () => {
            const lessonId = btn.dataset.lessonId;
            try {
                await api('/favorites/' + lessonId, { method: 'DELETE' });
                setMsg('Удалено из избранного', true);
                await showProfile();
            } catch (e) { setMsg(e.message); }
        };
    });
}

/* ── роутер ── */
async function route() {
    setMsg('');
    const hash = location.hash || '#/';
    try {
        if (hash === '#/' || hash === '#') { await showHome(); return; }
        if (hash === '#/profile')           { await showProfile(); return; }
        if (hash.startsWith('#/category/')) { await showCategory(hash.split('/')[2]); return; }
        if (hash.startsWith('#/lesson/'))   { await showLesson(hash.split('/')[2]); return; }
        if (hash.startsWith('#/search?'))   {
            const q = new URLSearchParams(hash.replace('#/search?', '')).get('q') || '';
            await showSearch(q);
            document.getElementById('search').value = q;
            return;
        }
        await showHome();
    } catch (e) {
        app.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><p>${esc(e.message)}</p></div>`;
    }
}

/* ── поиск ── */
function doSearch() {
    const q = document.getElementById('search').value.trim();
    if (q) location.hash = '#/search?' + new URLSearchParams({ q });
}

document.getElementById('search').addEventListener('keydown', e => {
    if (e.key === 'Enter') doSearch();
});
document.getElementById('search-btn').addEventListener('click', doSearch);

/* ── форма авторизации ── */
document.getElementById('btn-submit').onclick = async () => {
    const body = {
        email:       document.getElementById('email').value,
        password:    document.getElementById('password').value,
        displayName: document.getElementById('name').value
    };
    try {
        const path    = registerMode ? '/auth/register' : '/auth/login';
        const payload = registerMode ? JSON.stringify(body)
                                     : JSON.stringify({ email: body.email, password: body.password });
        const data = await api(path, { method: 'POST', body: payload });
        token = data.token;
        user  = data.user;
        localStorage.setItem('token', token);
        authBox.classList.add('hidden');
        renderAuth();
        setMsg('Добро пожаловать!', true);
        route();
    } catch (err) { setMsg(err.message); }
};

document.getElementById('auth-toggle').onclick = () => {
    registerMode = !registerMode;
    document.getElementById('auth-heading').textContent = registerMode ? 'Регистрация' : 'Вход';
    document.getElementById('name').classList.toggle('hidden', !registerMode);
    document.getElementById('auth-toggle').textContent = registerMode ? 'Уже есть аккаунт' : 'Регистрация';
    document.getElementById('btn-submit').textContent  = registerMode ? 'Зарегистрироваться' : 'Войти';
};

document.getElementById('demo-login').onclick = () => {
    document.getElementById('email').value    = 'demo@example.com';
    document.getElementById('password').value = 'demo123';
    document.getElementById('btn-submit').click();
};

window.addEventListener('hashchange', route);

(async () => {
    await loadMe();
    renderAuth();
    await route();
})();
