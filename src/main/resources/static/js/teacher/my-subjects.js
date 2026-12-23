document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('TEACHER', 'my-subjects');
  if (!user) return;
  try {
    const list = await apiGet('/api/teacher/assignments');
    const bySubject = {};
    list.forEach(a => {
      const key = a.subjectName + ' (' + a.subjectCode + ')';
      (bySubject[key] = bySubject[key] || []).push(a);
    });
    const names = Object.keys(bySubject).sort();
    setContent(pageHeader('My subjects', 'Subjects you teach, with the classes that take them.') +
      (names.length ? `<div class="row g-3">${names.map(n => `<div class="col-md-6 col-xl-4"><div class="card h-100"><div class="card-header">${esc(n)}</div>
        <ul class="list-group list-group-flush">${bySubject[n].map(a => `<li class="list-group-item d-flex justify-content-between align-items-center">
          <span>${esc(a.className)}</span><a class="btn btn-sm btn-outline-primary" href="/teacher/marks-entry.html?assignment=${a.id}">Enter marks</a></li>`).join('')}</ul></div></div>`).join('')}</div>`
        : '<div class="card"><div class="empty">No subjects are assigned to you yet.</div></div>'));
  } catch (err) { showError(err); }
});
