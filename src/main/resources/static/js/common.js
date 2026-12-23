/* Shared layout (navbar + sidebar), role guard and small UI helpers. */
const MENUS = {
  ADMIN: [
    ['dashboard', 'Dashboard', 'bi-speedometer2'],
    ['students', 'Students', 'bi-people'],
    ['teachers', 'Teachers', 'bi-person-workspace'],
    ['departments', 'Departments', 'bi-building'],
    ['academic-years', 'Academic years', 'bi-calendar3'],
    ['classes', 'Classes', 'bi-journal-bookmark'],
    ['sections', 'Sections', 'bi-diagram-3'],
    ['subjects', 'Subjects', 'bi-book'],
    ['assignments', 'Teacher assignments', 'bi-link-45deg'],
    ['marks', 'All marks', 'bi-card-checklist']
  ],
  TEACHER: [
    ['dashboard', 'Dashboard', 'bi-speedometer2'],
    ['my-classes', 'My classes', 'bi-journal-bookmark'],
    ['my-subjects', 'My subjects', 'bi-book'],
    ['my-students', 'My students', 'bi-people'],
    ['marks-entry', 'Enter marks', 'bi-pencil-square']
  ],
  STUDENT: [
    ['dashboard', 'Dashboard', 'bi-speedometer2'],
    ['profile', 'My profile', 'bi-person-vcard'],
    ['subjects', 'My subjects', 'bi-book'],
    ['marks', 'My marks', 'bi-card-checklist']
  ]
};
const BASE_PATH = { ADMIN: '/admin/', TEACHER: '/teacher/', STUDENT: '/student/' };

function esc(value) {
  if (value === null || value === undefined) return '';
  return String(value).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}
function fmtDate(v) {
  if (!v) return '—';
  const d = new Date(String(v).length === 10 ? v + 'T00:00:00' : v);
  return d.toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' });
}
function fmtDateTime(v) {
  return v ? new Date(v).toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' }) : '—';
}
function num(v) { return v === null || v === undefined ? '—' : Number(v).toString(); }
function pctBadge(p) {
  const cls = p >= 75 ? 'good' : p >= 40 ? 'mid' : 'low';
  return `<span class="pct ${cls}">${Number(p).toFixed(1)}%</span>`;
}
function statCard(icon, label, value, alt) {
  return `<div class="col-6 col-md-4 col-xl-3"><div class="stat ${alt ? 'alt' : ''}">
    <div class="stat-label"><i class="bi ${icon}"></i>${esc(label)}</div><div class="stat-value">${esc(value)}</div></div></div>`;
}
function pageHeader(title, subtitle) {
  return `<div class="mb-4"><h1 class="page-title">${esc(title)}</h1><div class="page-sub">${esc(subtitle || '')}</div></div>`;
}

function toast(message, type = 'success') {
  const area = document.getElementById('toast-area');
  const el = document.createElement('div');
  el.className = `toast align-items-center text-bg-${type} border-0`;
  el.setAttribute('role', 'alert');
  el.innerHTML = `<div class="d-flex"><div class="toast-body">${esc(message)}</div>
    <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button></div>`;
  area.appendChild(el);
  new bootstrap.Toast(el, { delay: 4000 }).show();
  el.addEventListener('hidden.bs.toast', () => el.remove());
}
function errorText(err) {
  let msg = (err && err.message) || 'Something went wrong';
  if (err && err.fieldErrors) msg += ' — ' + Object.values(err.fieldErrors).join('; ');
  return msg;
}
function showError(err) {
  if (err && err.status === 401) return;
  toast(errorText(err), 'danger');
}

async function logout() {
  try { await fetch('/api/auth/logout', { method: 'POST', credentials: 'same-origin' }); } catch (e) { /* ignore */ }
  window.location.href = '/login.html';
}

function renderNavbar(user) {
  document.getElementById('navbar').innerHTML = `
    <nav class="topbar">
      <button class="btn btn-link text-white d-lg-none me-1 p-0" id="menu-toggle" aria-label="Toggle menu"><i class="bi bi-list fs-2"></i></button>
      <a class="brand" href="${esc(user.homeUrl)}"><i class="bi bi-mortarboard-fill"></i>SMS<span>  </span></a>
      <div class="ms-auto d-flex align-items-center gap-3">
        <div class="text-end d-none d-sm-block lh-sm">
          <div class="fw-semibold small">${esc(user.displayName)}</div>
          <span class="role-chip">${esc(user.role)}</span>
        </div>
        <button class="btn btn-sm btn-outline-light" id="logout-btn"><i class="bi bi-box-arrow-right"></i> Log out</button>
      </div>
    </nav>`;
  document.getElementById('logout-btn').addEventListener('click', logout);
  document.getElementById('menu-toggle').addEventListener('click', () => {
    document.getElementById('sidebar').classList.toggle('open');
  });
}

function renderSidebar(role, activePage) {
  const links = MENUS[role].map(([page, label, icon]) =>
    `<a href="${BASE_PATH[role]}${page}.html" class="${page === activePage ? 'active' : ''}"><i class="bi ${icon}"></i>${esc(label)}</a>`).join('');
  document.getElementById('sidebar').innerHTML = `<nav>${links}</nav>`;
}

/** Call first on every portal page: checks the login, checks the role, then draws the navbar and sidebar. */
async function initPage(role, page) {
  let user = null;
  try {
    const res = await fetch('/api/auth/me', { credentials: 'same-origin' });
    if (res.ok) user = await res.json();
  } catch (e) { /* fall through */ }
  if (!user) { window.location.href = '/login.html'; return null; }
  if (user.role !== role) { window.location.href = user.homeUrl; return null; }
  renderNavbar(user);
  renderSidebar(role, page);
  return user;
}

function setContent(html) { document.getElementById('page-content').innerHTML = html; }
