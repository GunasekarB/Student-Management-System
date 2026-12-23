document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('TEACHER', 'marks-entry');
  if (!user) return;
  let assignments;
  try { assignments = await apiGet('/api/teacher/assignments'); } catch (err) { return showError(err); }
  if (!assignments.length) { setContent(pageHeader('Enter marks') + '<div class="card"><div class="empty">No classes are assigned to you yet.</div></div>'); return; }

  const wanted = new URLSearchParams(location.search).get('assignment');
  setContent(pageHeader('Enter marks', 'Pick a class and subject, type each student’s marks, then save the row.') + `
    <div class="mb-3" style="max-width:420px"><label class="form-label" for="assignment">Class and subject</label>
      <select id="assignment" class="form-select">${assignments.map(a =>
        `<option value="${a.id}" ${String(a.id) === wanted ? 'selected' : ''}>${esc(a.className)} — ${esc(a.subjectName)}</option>`).join('')}</select></div>
    <div class="card mb-4"><div class="table-responsive"><table class="table align-middle">
      <thead><tr><th>Student</th><th>Marks obtained</th><th>Out of</th><th>Remarks</th><th>Last updated</th><th></th></tr></thead>
      <tbody id="entry-body"></tbody></table></div></div>
    <div class="card"><div class="card-header">All marks I have entered</div><div class="table-responsive"><table class="table align-middle">
      <thead><tr><th>Student</th><th>Class</th><th>Subject</th><th>Marks</th><th>%</th><th>Remarks</th><th>Updated</th></tr></thead>
      <tbody id="mine-body"></tbody></table></div></div>`);

  const select = document.getElementById('assignment');
  const entryBody = document.getElementById('entry-body');
  const mineBody = document.getElementById('mine-body');

  async function loadEntry() {
    try {
      const [students, marks] = await Promise.all([
        apiGet('/api/teacher/assignments/' + select.value + '/students'),
        apiGet('/api/teacher/assignments/' + select.value + '/marks')]);
      const byStudent = {};
      marks.forEach(m => byStudent[m.studentId] = m);
      entryBody.innerHTML = students.length ? students.map(s => {
        const m = byStudent[s.id];
        return `<tr data-student="${s.id}" data-mark="${m ? m.id : ''}">
          <td>${esc(s.fullName)}<div class="small text-muted">${esc(s.admissionNumber)} · ${esc(s.sectionName)}</div></td>
          <td><input type="number" min="0" step="0.01" class="form-control mark-input" data-f="obtained" value="${m ? m.marksObtained : ''}"></td>
          <td><input type="number" min="0.01" step="0.01" class="form-control mark-input" data-f="max" value="${m ? m.maxMarks : 100}"></td>
          <td><input type="text" maxlength="255" class="form-control remark-input" data-f="remarks" value="${m ? esc(m.remarks || '') : ''}"></td>
          <td class="text-nowrap small text-muted">${m ? fmtDateTime(m.updatedDate) : 'Not entered'}</td>
          <td class="text-end"><button class="btn btn-sm ${m ? 'btn-outline-primary' : 'btn-primary'}" data-save>${m ? 'Update' : 'Save'}</button></td></tr>`;
      }).join('') : '<tr><td colspan="6" class="empty">No students in this class yet.</td></tr>';
    } catch (err) { showError(err); }
  }

  async function loadMine() {
    try {
      const marks = await apiGet('/api/teacher/marks');
      mineBody.innerHTML = marks.length ? marks.map(m => `<tr><td>${esc(m.studentName)}</td><td>${esc(m.className)} – ${esc(m.sectionName)}</td>
        <td>${esc(m.subjectName)}</td><td>${num(m.marksObtained)} / ${num(m.maxMarks)}</td><td>${pctBadge(m.percentage)}</td>
        <td>${esc(m.remarks)}</td><td class="text-nowrap">${fmtDateTime(m.updatedDate)}</td></tr>`).join('')
        : '<tr><td colspan="7" class="empty">You have not entered any marks yet.</td></tr>';
    } catch (err) { showError(err); }
  }

  entryBody.addEventListener('click', async (e) => {
    const btn = e.target.closest('button[data-save]');
    if (!btn) return;
    const row = btn.closest('tr');
    const val = f => row.querySelector('[data-f="' + f + '"]').value;
    const obtained = val('obtained'), max = val('max');
    if (obtained === '' || max === '') return toast('Enter both marks obtained and maximum marks', 'warning');
    if (Number(obtained) > Number(max)) return toast('Marks obtained cannot exceed maximum marks', 'danger');
    const body = { marksObtained: Number(obtained), maxMarks: Number(max), remarks: val('remarks') || null };
    btn.disabled = true;
    try {
      if (row.dataset.mark) {
        await apiPut('/api/teacher/marks/' + row.dataset.mark, body);
        toast('Marks updated');
      } else {
        await apiPost('/api/teacher/marks', { ...body, studentId: Number(row.dataset.student), assignmentId: Number(select.value) });
        toast('Marks saved');
      }
      await Promise.all([loadEntry(), loadMine()]);
    } catch (err) { showError(err); btn.disabled = false; }
  });

  select.addEventListener('change', loadEntry);
  loadEntry();
  loadMine();
});
