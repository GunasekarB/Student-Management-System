document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'assignments');
  if (!user) return;
  createCrud({
    title: 'Teacher assignments', subtitle: 'Decide which teacher teaches which subject to which class. Teachers only see what is assigned here.',
    singular: 'Assignment', addLabel: 'Assign a teacher', noEdit: true,
    endpoint: '/api/admin/assignments',
    columns: [
      { label: 'Teacher', key: 'teacherName' },
      { label: 'Subject', render: r => esc(r.subjectName + ' (' + r.subjectCode + ')') },
      { label: 'Class', key: 'className' }
    ],
    fields: [
      { name: 'teacherId', label: 'Teacher', type: 'select', required: true, optionsEndpoint: '/api/admin/teachers', optionLabel: o => o.firstName + ' ' + o.lastName + ' (' + o.employeeNumber + ')', col: 12 },
      { name: 'subjectId', label: 'Subject', type: 'select', required: true, optionsEndpoint: '/api/admin/subjects', optionLabel: o => o.name + ' (' + o.code + ')' },
      { name: 'classId', label: 'Class', type: 'select', required: true, optionsEndpoint: '/api/admin/classes', optionLabel: o => o.name }
    ]
  });
});
