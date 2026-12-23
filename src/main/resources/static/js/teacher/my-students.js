document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('TEACHER', 'my-students');
  if (!user) return;
  let assignments;
  try { assignments = await apiGet('/api/teacher/assignments'); } catch (err) { return showError(err); }
  if (!assignments.length) { setContent(pageHeader('My students') + '<div class="card"><div class="empty">No classes are assigned to you yet.</div></div>'); return; }

  const wanted = new URLSearchParams(location.search).get('assignment');
  setContent(pageHeader('My students', 'Students in the classes you teach.') + `
    <div class="mb-3" style="max-width:420px"><label class="form-label" for="assignment">Class and subject</label>
      <select id="assignment" class="form-select">${assignments.map(a =>
        `<option value="${a.id}" ${String(a.id) === wanted ? 'selected' : ''}>${esc(a.className)} — ${esc(a.subjectName)}</option>`).join('')}</select></div>
    <div class="card"><div class="table-responsive"><table class="table table-hover align-middle">
      <thead><tr><th>Admission no.</th><th>Name</th><th>Class</th><th>Section</th></tr></thead><tbody id="students-body"></tbody></table></div></div>`);

  const select = document.getElementById('assignment');
  const body = document.getElementById('students-body');
  async function load() {
    try {
      const students = await apiGet('/api/teacher/assignments/' + select.value + '/students');
      body.innerHTML = students.length ? students.map(s => `<tr><td>${esc(s.admissionNumber)}</td><td>${esc(s.fullName)}</td>
        <td>${esc(s.className)}</td><td>${esc(s.sectionName)}</td></tr>`).join('')
        : '<tr><td colspan="4" class="empty">No students in this class yet.</td></tr>';
    } catch (err) { showError(err); }
  }
  select.addEventListener('change', load);
  load();
});
