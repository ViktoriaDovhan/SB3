// src/main/resources/static/js/app.js
async function apiFetch(method, url, data) {
    const opts = {method, headers: {}};
    if (method !== 'GET' && method !== 'HEAD') {
        opts.headers['Content-Type'] = 'application/json';
        opts.body = JSON.stringify(data ?? {});
    }
    const r = await fetch(url, opts);
    const text = await r.text();
    let json;
    try {
        json = text ? JSON.parse(text) : {status: r.status};
    } catch {
        json = {status: r.status, raw: text};
    }
    return {ok: r.ok, status: r.status, json};
}

function buildUrl(form) {
    let url = form.dataset.path || '';
    const t = form.dataset.pathTemplate;
    if (t) url = t.replace(/\{(\w+)\}/g, (_, k) => (form.elements[k]?.value ?? ''));
    if (form.dataset.query) {
        const params = new URLSearchParams();
        form.dataset.query.split(',').map(s => s.trim()).filter(Boolean)
            .forEach(k => {
                const v = form.elements[k]?.value;
                if (v) params.set(k, v);
            });
        url += (url.includes('?') ? '&' : '?') + params.toString();
    }
    return url;
}

function formDataJSON(form) {
    const data = {};
    for (const el of form.elements) {
        if (!el.name || el.type === 'submit') continue;
        if (form.dataset.pathTemplate && form.dataset.pathTemplate.includes(`{${el.name}}`)) continue;
        if (form.dataset.query && form.dataset.query.split(',').includes(el.name)) continue;
        if (el.value !== '') data[el.name] = el.type === 'number' ? Number(el.value) : el.value;
    }
    return data;
}

function setStatus(section, ok, status, payload) {
    const el = document.querySelector(`#status-${section}`);
    if (el) el.textContent = (ok ? '✓ ' : '✗ ') + status + (payload?.error ? ` · ${payload.error}` : '');
}

function setConsole(section, payload) {
    const el = document.querySelector(`#console-${section}`);
    if (el) el.textContent = JSON.stringify(payload, null, 2);
}

async function writeList(section) {
    if (section === 'news') {
        const r = await apiFetch('GET', '/api/news');
        setConsole('news', r.json);
    } else if (section === 'matches') {
        const r = await apiFetch('GET', '/api/matches');
        setConsole('matches', r.json);
    } else if (section === 'forum') {
        const r = await apiFetch('GET', '/api/forum/topics');
        setConsole('forum', r.json);
    }
}

// Делегований submit — не даємо сторінці перезавантажуватись
document.addEventListener('submit', async (e) => {
    const form = e.target;
    if (!form.classList?.contains('api-form')) return;
    e.preventDefault();

    const section = form.dataset.section;
    const method = (form.dataset.method || 'POST').toUpperCase();
    const url = buildUrl(form);
    const data = formDataJSON(form);

    const {ok, status, json} = await apiFetch(method, url, data);
    setStatus(section, ok, status, json);
    setConsole(section, json);

    if (['POST', 'PUT', 'PATCH', 'DELETE'].includes(method)) {
        await writeList(section); // після мутації показуємо оновлений список у ТОМУ Ж блоці
    }
}, true);

// Кнопки "Оновити список"
document.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-refresh]');
    if (!btn) return;
    writeList(btn.dataset.refresh);
});

// Початкове завантаження
document.addEventListener('DOMContentLoaded', () => {
    writeList('news');
    writeList('matches');
    writeList('forum');
});
