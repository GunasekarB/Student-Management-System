document.addEventListener('DOMContentLoaded', async () => {
  const user = await initPage('ADMIN', 'teachers');
  if (!user) return;
  createCrud({
    title: 'Teachers', subtitle: 'Creating a teacher also creates their login account.', singular: 'Teacher', addLabel: 'Add teacher',
    endpoint: '/api/admin/teachers',
    columns: [
      { label: 'Employee no.', key: 'employeeNumber' },
      { label: 'Name', render: r => esc(r.firstName + ' ' + r.lastName) },
      { label: 'Username', key: 'username' },
      { label: 'Department', key: 'departmentName' },
      { label: 'Email', key: 'email' }
    ],
    fields: [
      { name: 'username', label: 'Username', requiredOnCreate: true },
      { name: 'password', label: 'Password (min 6 characters)', type: 'password', requiredOnCreate: true },
      { name: 'employeeNumber', label: 'Employee number', required: true },
      { name: 'departmentId', label: 'Department', type: 'select', required: true, optionsEndpoint: '/api/admin/departments', optionLabel: o => o.name },
      { name: 'firstName', label: 'First name', required: true },
      { name: 'lastName', label: 'Last name', required: true },
      { name: 'email', label: 'Email', type: 'email' },
      { name: 'phone', label: 'Phone' }
    ]
  });
});
