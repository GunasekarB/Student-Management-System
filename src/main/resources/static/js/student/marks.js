document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('STUDENT', 'marks');
  if (!user) return;
  try {
    const s = await apiGet('/api/student/marks');
    setContent(pageHeader('My marks', 'Marks entered by your teachers.') + `
      <div class="row g-3 mb-4">
        ${statCard('bi-123', 'Total obtained', num(s.totalMarksObtained) + ' / ' + num(s.totalMaxMarks))}
        ${statCard('bi-graph-up', 'Average marks', num(s.averageMarks), true)}
        ${statCard('bi-percent', 'Average percentage', Number(s.averagePercentage).toFixed(1) + '%')}
      </div>
      <div class="card"><div class="table-responsive"><table class="table table-hover align-middle">
        <thead><tr><th>Subject</th><th>Marks</th><th>%</th><th>Remarks</th><th>Updated</th></tr></thead><tbody>
        ${s.marks.length ? s.marks.map(m => `<tr><td>${esc(m.subjectName)} <span class="text-muted">(${esc(m.subjectCode)})</span></td>
          <td>${num(m.marksObtained)} / ${num(m.maxMarks)}</td><td>${pctBadge(m.percentage)}</td><td>${esc(m.remarks)}</td>
          <td class="text-nowrap">${fmtDateTime(m.updatedDate)}</td></tr>`).join('')
          : '<tr><td colspan="5" class="empty">No marks have been entered for you yet.</td></tr>'}
        </tbody></table></div></div>`);
  } catch (err) { showError(err); }
});
