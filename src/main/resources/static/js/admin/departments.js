document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'departments');
  if (!user) return;
  createCrud({
    title: 'Departments', subtitle: 'Teachers and subjects belong to a department.', singular: 'Department', addLabel: 'Add department',
    endpoint: '/api/admin/departments',
    columns: [{ label: 'Name', key: 'name' }, { label: 'Description', key: 'description' }],
    fields: [
      { name: 'name', label: 'Department name', required: true, col: 12 },
      { name: 'description', label: 'Description', type: 'textarea', col: 12 }
    ]
  });
});
