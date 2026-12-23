document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'dashboard');
  if (!user) return;
  try {
    const s = await apiGet('/api/admin/dashboard');
    setContent(pageHeader('School overview', 'What is in the register right now.') + `<div class="row g-3">
      ${statCard('bi-people', 'Students', s.students)}
      ${statCard('bi-person-workspace', 'Teachers', s.teachers)}
      ${statCard('bi-building', 'Departments', s.departments, true)}
      ${statCard('bi-journal-bookmark', 'Classes', s.classes, true)}
      ${statCard('bi-diagram-3', 'Sections', s.sections)}
      ${statCard('bi-book', 'Subjects', s.subjects)}
      ${statCard('bi-link-45deg', 'Teacher assignments', s.assignments, true)}
      ${statCard('bi-card-checklist', 'Marks recorded', s.marksRecords, true)}
    </div>`);
  } catch (err) { showError(err); }
});
