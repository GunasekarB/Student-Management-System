/* A reusable list + add/edit/delete screen. Each admin page only describes its columns and form fields. */
async function createCrud(cfg) {
  const root = document.getElementById('page-content');
  const state = { rows: [], editing: null, options: {} };

  root.innerHTML = `
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
      <div><h1 class="page-title">${esc(cfg.title)}</h1><div class="page-sub">${esc(cfg.subtitle || '')}</div></div>
      <div class="d-flex gap-2">
        <input id="crud-search" class="form-control" placeholder="Search…" style="max-width:220px" aria-label="Search">
        <button id="crud-add" class="btn btn-primary text-nowrap"><i class="bi bi-plus-lg"></i> ${esc(cfg.addLabel || 'Add new')}</button>
      </div>
    </div>
    <div class="card"><div class="table-responsive"><table class="table table-hover align-middle">
      <thead><tr>${cfg.columns.map(c => `<th>${esc(c.label)}</th>`).join('')}<th class="text-end">Actions</th></tr></thead>
      <tbody id="crud-body"></tbody></table></div></div>
    <div class="modal fade" id="crud-modal" tabindex="-1" aria-hidden="true"><div class="modal-dialog modal-lg"><div class="modal-content">
      <form id="crud-form" novalidate>
        <div class="modal-header"><h5 class="modal-title" id="crud-modal-title"></h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button></div>
        <div class="modal-body"><div class="row g-3" id="crud-fields"></div><div id="crud-error" class="text-danger small mt-3"></div></div>
        <div class="modal-footer"><button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button>
          <button type="submit" class="btn btn-primary">Save changes</button></div>
      </form></div></div></div>`;

  const body = document.getElementById('crud-body');
  const search = document.getElementById('crud-search');
  const form = document.getElementById('crud-form');
  const fieldsBox = document.getElementById('crud-fields');
  const errorBox = document.getElementById('crud-error');
  const modal = new bootstrap.Modal(document.getElementById('crud-modal'));

  async function loadOptions() {
    for (const f of cfg.fields.filter(x => x.optionsEndpoint)) {
      const data = await apiGet(f.optionsEndpoint);
      state.options[f.name] = data.map(o => ({ value: o.id, label: f.optionLabel(o) }));
    }
  }

  async function load() {
    state.rows = await apiGet(cfg.endpoint);
    renderRows();
  }

  function renderRows() {
    const q = search.value.trim().toLowerCase();
    const rows = q ? state.rows.filter(r => JSON.stringify(Object.values(r)).toLowerCase().includes(q)) : state.rows;
    if (!rows.length) {
      body.innerHTML = `<tr><td colspan="${cfg.columns.length + 1}" class="empty">Nothing here yet. Use “${esc(cfg.addLabel || 'Add new')}” to create the first record.</td></tr>`;
      return;
    }
    body.innerHTML = rows.map(r => {
      const cells = cfg.columns.map(c => `<td>${c.render ? c.render(r) : esc(r[c.key])}</td>`).join('');
      const edit = cfg.noEdit ? '' : `<button class="btn btn-sm btn-outline-secondary" data-action="edit" data-id="${r.id}" aria-label="Edit"><i class="bi bi-pencil"></i></button>`;
      const del = `<button class="btn btn-sm btn-outline-danger" data-action="delete" data-id="${r.id}" aria-label="Delete"><i class="bi bi-trash"></i></button>`;
      return `<tr>${cells}<td class="text-end text-nowrap">${edit} ${del}</td></tr>`;
    }).join('');
  }

  function fieldHtml(f, item) {
    const editing = !!item;
    const value = item ? (item[f.name] ?? '') : (f.default ?? '');
    const required = f.required || (f.requiredOnCreate && !editing);
    const col = f.col || 6;
    if (f.type === 'checkbox') {
      return `<div class="col-md-${col}"><div class="form-check mt-4"><input class="form-check-input" type="checkbox" name="${f.name}" id="f-${f.name}" ${value === true ? 'checked' : ''}>
        <label class="form-check-label" for="f-${f.name}">${esc(f.label)}</label></div></div>`;
    }
    const label = `<label class="form-label" for="f-${f.name}">${esc(f.label)}${required ? ' <span class="text-danger">*</span>' : ''}</label>`;
    let input;
    if (f.type === 'select') {
      const opts = (state.options[f.name] || []).map(o =>
        `<option value="${o.value}" ${String(o.value) === String(value) ? 'selected' : ''}>${esc(o.label)}</option>`).join('');
      input = `<select class="form-select" name="${f.name}" id="f-${f.name}"><option value="">Choose…</option>${opts}</select>`;
    } else if (f.type === 'textarea') {
      input = `<textarea class="form-control" name="${f.name}" id="f-${f.name}" rows="3">${esc(value)}</textarea>`;
    } else {
      const hint = f.type === 'password' && editing ? ' placeholder="Leave blank to keep the current password"' : '';
      input = `<input class="form-control" type="${f.type || 'text'}" name="${f.name}" id="f-${f.name}" value="${f.type === 'password' ? '' : esc(value)}"${hint} autocomplete="off">`;
    }
    return `<div class="col-md-${col}">${label}${input}</div>`;
  }

  function openForm(item) {
    state.editing = item ? item.id : null;
    errorBox.textContent = '';
    document.getElementById('crud-modal-title').textContent = item ? 'Edit ' + cfg.singular : (cfg.addLabel || 'Add ' + cfg.singular);
    fieldsBox.innerHTML = cfg.fields.map(f => fieldHtml(f, item)).join('');
    modal.show();
  }

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    errorBox.textContent = '';
    const payload = {};
    for (const f of cfg.fields) {
      const el = form.elements[f.name];
      let v;
      if (f.type === 'checkbox') {
        v = el.checked;
      } else {
        v = f.type === 'password' ? el.value : el.value.trim();
        if (v === '') v = null;
        else if (f.type === 'select' || f.type === 'number') v = Number(v);
      }
      const required = f.required || (f.requiredOnCreate && state.editing === null);
      if (required && v === null) { errorBox.textContent = f.label + ' is required'; return; }
      payload[f.name] = v;
    }
    try {
      if (state.editing === null) await apiPost(cfg.endpoint, payload);
      else await apiPut(cfg.endpoint + '/' + state.editing, payload);
      modal.hide();
      toast(state.editing === null ? cfg.singular + ' created' : cfg.singular + ' updated');
      await load();
    } catch (err) {
      errorBox.textContent = errorText(err);
    }
  });

  body.addEventListener('click', async (e) => {
    const btn = e.target.closest('button[data-action]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    if (btn.dataset.action === 'edit') {
      openForm(state.rows.find(r => r.id === id));
    } else if (confirm('Delete this ' + cfg.singular.toLowerCase() + '? This cannot be undone.')) {
      try { await apiDelete(cfg.endpoint + '/' + id); toast(cfg.singular + ' deleted'); await load(); }
      catch (err) { showError(err); }
    }
  });

  document.getElementById('crud-add').addEventListener('click', () => openForm(null));
  search.addEventListener('input', renderRows);

  try { await loadOptions(); await load(); } catch (err) { showError(err); }
}
