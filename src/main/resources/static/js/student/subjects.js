document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('STUDENT', 'subjects');
  if (!user) return;
  try {
    const list = await apiGet('/api/student/subjects');
    setContent(pageHeader('My subjects', 'Subjects taught to your class and who teaches them.') + `<div class="card"><div class="table-responsive"><table class="table table-hover align-middle">
      <thead><tr><th>Code</th><th>Subject</th><th>Teacher</th><th>Class</th></tr></thead><tbody>
      ${list.length ? list.map(a => `<tr><td>${esc(a.subjectCode)}</td><td>${esc(a.subjectName)}</td><td>${esc(a.teacherName)}</td><td>${esc(a.className)}</td></tr>`).join('')
        : '<tr><td colspan="4" class="empty">No subjects have been assigned to your class yet.</td></tr>'}
      </tbody></table></div></div>`);
  } catch (err) { showError(err); }
});
