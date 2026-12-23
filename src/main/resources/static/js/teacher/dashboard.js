document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('TEACHER', 'dashboard');
  if (!user) return;
  try {
    const [d, assignments] = await Promise.all([apiGet('/api/teacher/dashboard'), apiGet('/api/teacher/assignments')]);
    setContent(pageHeader('Welcome, ' + d.teacherName, d.department + ' department') + `
      <div class="row g-3 mb-4">
        ${statCard('bi-link-45deg', 'Assignments', d.assignments)}
        ${statCard('bi-journal-bookmark', 'Classes', d.classes, true)}
        ${statCard('bi-book', 'Subjects', d.subjects)}
        ${statCard('bi-people', 'Students', d.students, true)}
        ${statCard('bi-card-checklist', 'Marks entered', d.marksEntered)}
      </div>
      <div class="card"><div class="card-header">Where you teach</div>
        <div class="table-responsive"><table class="table align-middle"><thead><tr><th>Subject</th><th>Class</th><th></th></tr></thead><tbody>
        ${assignments.length ? assignments.map(a => `<tr><td>${esc(a.subjectName)} <span class="text-muted">(${esc(a.subjectCode)})</span></td><td>${esc(a.className)}</td>
          <td class="text-end"><a class="btn btn-sm btn-primary" href="/teacher/marks-entry.html?assignment=${a.id}">Enter marks</a></td></tr>`).join('')
          : '<tr><td colspan="3" class="empty">No classes are assigned to you yet. Ask an admin to assign you.</td></tr>'}
        </tbody></table></div></div>`);
  } catch (err) { showError(err); }
});
