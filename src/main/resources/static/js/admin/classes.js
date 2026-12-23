document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'classes');
  if (!user) return;
  createCrud({
    title: 'Classes', subtitle: 'Grades or years such as “Grade 10”. Add sections to each class.', singular: 'Class', addLabel: 'Add class',
    endpoint: '/api/admin/classes',
    columns: [{ label: 'Name', key: 'name' }, { label: 'Description', key: 'description' }],
    fields: [
      { name: 'name', label: 'Class name', required: true, col: 12 },
      { name: 'description', label: 'Description', type: 'textarea', col: 12 }
    ]
  });
});
