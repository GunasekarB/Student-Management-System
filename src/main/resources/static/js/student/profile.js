document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('STUDENT', 'profile');
  if (!user) return;
  try {
    const p = await apiGet('/api/student/profile');
    const row = (k, v) => `<div class="col-sm-6"><div class="text-muted small">${esc(k)}</div><div class="fw-semibold">${esc(v || '—')}</div></div>`;
    setContent(pageHeader('My profile', 'Ask an admin if something here is wrong.') + `<div class="card"><div class="card-body"><div class="row g-4">
      ${row('Full name', p.firstName + ' ' + p.lastName)}${row('Admission number', p.admissionNumber)}
      ${row('Username', p.username)}${row('Date of birth', p.dateOfBirth ? fmtDate(p.dateOfBirth) : '')}
      ${row('Class', p.className)}${row('Section', p.sectionName)}
      ${row('Academic year', p.academicYearName)}${row('Email', p.email)}${row('Phone', p.phone)}
    </div></div></div>`);
  } catch (err) { showError(err); }
});
