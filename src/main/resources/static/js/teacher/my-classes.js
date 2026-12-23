document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('TEACHER', 'my-classes');
  if (!user) return;
  try {
    const list = await apiGet('/api/teacher/assignments');
    const byClass = {};
    list.forEach(a => (byClass[a.className] = byClass[a.className] || []).push(a));
    const names = Object.keys(byClass).sort();
    setContent(pageHeader('My classes', 'Classes you teach, with the subjects you teach in each.') +
      (names.length ? `<div class="row g-3">${names.map(n => `<div class="col-md-6 col-xl-4"><div class="card h-100"><div class="card-header">${esc(n)}</div>
        <ul class="list-group list-group-flush">${byClass[n].map(a => `<li class="list-group-item d-flex justify-content-between align-items-center">
          <span>${esc(a.subjectName)}</span><a class="btn btn-sm btn-outline-primary" href="/teacher/my-students.html?assignment=${a.id}">Students</a></li>`).join('')}</ul></div></div>`).join('')}</div>`
        : '<div class="card"><div class="empty">No classes are assigned to you yet.</div></div>'));
  } catch (err) { showError(err); }
});
