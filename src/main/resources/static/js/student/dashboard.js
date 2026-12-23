document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('STUDENT', 'dashboard');
  if (!user) return;
  try {
    const d = await apiGet('/api/student/dashboard');
    setContent(pageHeader('Hello, ' + d.fullName, d.className + ' – Section ' + d.sectionName + ' · ' + d.academicYear) + `
      <div class="row g-3">
        ${statCard('bi-book', 'Subjects', d.subjects)}
        ${statCard('bi-card-checklist', 'Marks recorded', d.marksRecorded, true)}
        ${statCard('bi-123', 'Total marks', num(d.totalMarks))}
        ${statCard('bi-graph-up', 'Average marks', num(d.averageMarks), true)}
      </div>
      <div class="mt-4"><a class="btn btn-primary" href="/student/marks.html">See my marks</a></div>`);
  } catch (err) { showError(err); }
});
