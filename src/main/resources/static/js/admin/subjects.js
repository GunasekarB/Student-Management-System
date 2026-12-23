document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'subjects');
  if (!user) return;
  createCrud({
    title: 'Subjects', subtitle: 'Every subject belongs to a department.', singular: 'Subject', addLabel: 'Add subject',
    endpoint: '/api/admin/subjects',
    columns: [{ label: 'Code', key: 'code' }, { label: 'Subject', key: 'name' }, { label: 'Department', key: 'departmentName' }],
    fields: [
      { name: 'name', label: 'Subject name', required: true },
      { name: 'code', label: 'Subject code', required: true },
      { name: 'departmentId', label: 'Department', type: 'select', required: true, optionsEndpoint: '/api/admin/departments', optionLabel: o => o.name }
    ]
  });
});
