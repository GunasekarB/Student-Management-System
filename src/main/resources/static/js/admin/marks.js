document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'marks');
  if (!user) return;
  let marks;
  try { marks = await apiGet('/api/admin/marks'); } catch (err) { return showError(err); }

  const classes = [...new Set(marks.map(m => m.className))].sort();
  const subjects = [...new Set(marks.map(m => m.subjectName))].sort();
  setContent(pageHeader('All marks', 'Marks entered by teachers. Admins can view them but not change them.') + `
    <div class="row g-2 mb-3">
      <div class="col-md-4"><input id="f-q" class="form-control" placeholder="Search student or admission no."></div>
      <div class="col-md-4"><select id="f-class" class="form-select"><option value="">All classes</option>${classes.map(c => `<option>${esc(c)}</option>`).join('')}</select></div>
      <div class="col-md-4"><select id="f-subject" class="form-select"><option value="">All subjects</option>${subjects.map(s => `<option>${esc(s)}</option>`).join('')}</select></div>
    </div>
    <div class="card"><div class="table-responsive"><table class="table table-hover align-middle">
      <thead><tr><th>Student</th><th>Class</th><th>Subject</th><th>Teacher</th><th>Marks</th><th>%</th><th>Remarks</th><th>Updated</th></tr></thead>
      <tbody id="marks-body"></tbody></table></div></div>`);

  const body = document.getElementById('marks-body');
  function draw() {
    const q = document.getElementById('f-q').value.trim().toLowerCase();
    const c = document.getElementById('f-class').value;
    const s = document.getElementById('f-subject').value;
    const rows = marks.filter(m => (!c || m.className === c) && (!s || m.subjectName === s) &&
      (!q || (m.studentName + ' ' + m.admissionNumber).toLowerCase().includes(q)));
    body.innerHTML = rows.length ? rows.map(m => `<tr>
      <td>${esc(m.studentName)}<div class="small text-muted">${esc(m.admissionNumber)}</div></td>
      <td>${esc(m.className)} – ${esc(m.sectionName)}</td><td>${esc(m.subjectName)}</td><td>${esc(m.teacherName)}</td>
      <td>${num(m.marksObtained)} / ${num(m.maxMarks)}</td><td>${pctBadge(m.percentage)}</td>
      <td>${esc(m.remarks)}</td><td class="text-nowrap">${fmtDateTime(m.updatedDate)}</td></tr>`).join('')
      : '<tr><td colspan="8" class="empty">No marks match these filters.</td></tr>';
  }
  ['f-q', 'f-class', 'f-subject'].forEach(id => document.getElementById(id).addEventListener('input', draw));
  draw();
});
